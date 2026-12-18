package com.hirofan.platform.video.service;

import com.hirofan.platform.common.core.result.PageResult;
import com.hirofan.platform.video.dto.VideoUploadDTO;
import com.hirofan.platform.video.dto.VideoVO;
import org.springframework.web.multipart.MultipartFile;

public interface VideoService {

    VideoVO upload(Long userId, MultipartFile file, VideoUploadDTO dto);

    VideoVO getById(Long id);

    PageResult<VideoVO> pageList(Long current, Long size, String keyword, String category);

    void delete(Long id, Long userId);

    void incrementViews(Long id);
}