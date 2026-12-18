package com.hirofan.platform.video.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hirofan.platform.common.core.exception.BizException;
import com.hirofan.platform.common.core.result.PageResult;
import com.hirofan.platform.video.client.MinioStorageClient;
import com.hirofan.platform.video.dto.VideoUploadDTO;
import com.hirofan.platform.video.dto.VideoVO;
import com.hirofan.platform.video.entity.Video;
import com.hirofan.platform.video.mapper.VideoMapper;
import com.hirofan.platform.video.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {

    private final VideoMapper videoMapper;
    private final MinioStorageClient minioClient;

    @Override
    @Transactional
    public VideoVO upload(Long userId, MultipartFile file, VideoUploadDTO dto) {
        if (file == null || file.isEmpty()) {
            throw new BizException("视频文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                : ".mp4";
        String objectKey = userId + "/" + IdUtil.fastSimpleUUID() + ext;

        minioClient.uploadRaw(file, objectKey);

        Video video = new Video();
        video.setUserId(userId);
        video.setTitle(dto.getTitle());
        video.setDescription(dto.getDescription());
        video.setCategory(dto.getCategory());
        video.setTags(dto.getTags());
        video.setRawObjectKey(objectKey);
        video.setFileSize(file.getSize());
        video.setStatus(0);
        video.setViews(0);
        video.setLikes(0);
        video.setComments(0);
        video.setCreateTime(LocalDateTime.now());
        video.setUpdateTime(LocalDateTime.now());
        video.setDeleted(0);
        videoMapper.insert(video);

        log.info("视频上传入库成功: videoId={}, userId={}", video.getId(), userId);
        return toVO(video);
    }

    @Override
    public VideoVO getById(Long id) {
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new BizException("视频不存在");
        }
        return toVO(video);
    }

    @Override
    public PageResult<VideoVO> pageList(Long current, Long size, String keyword, String category) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getStatus, 1);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Video::getTitle, keyword)
                    .or().like(Video::getDescription, keyword));
        }
        if (category != null && !category.isBlank()) {
            wrapper.eq(Video::getCategory, category);
        }
        wrapper.orderByDesc(Video::getViews);

        Page<Video> page = videoMapper.selectPage(
                Page.of(current == null ? 1 : current, size == null ? 10 : size), wrapper
        );

        return PageResult.of(
                page.getRecords().stream().map(this::toVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Video video = videoMapper.selectById(id);
        if (video == null) throw new BizException("视频不存在");
        if (!video.getUserId().equals(userId)) throw new BizException("无权删除此视频");

        videoMapper.deleteById(id);
        minioClient.delete(minioClient.getBucketRaw(), video.getRawObjectKey());
        log.info("视频已删除: videoId={}", id);
    }

    @Override
    public void incrementViews(Long id) {
        videoMapper.update(null,
                new LambdaUpdateWrapper<Video>()
                        .eq(Video::getId, id)
                        .setSql("views = views + 1")
        );
    }

    private VideoVO toVO(Video video) {
        VideoVO vo = new VideoVO();
        BeanUtils.copyProperties(video, vo);
        return vo;
    }
}