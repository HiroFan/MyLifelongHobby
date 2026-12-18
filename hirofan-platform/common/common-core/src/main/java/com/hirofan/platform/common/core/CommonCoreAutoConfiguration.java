package com.hirofan.platform.common.core;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

import com.hirofan.platform.common.core.exception.GlobalExceptionHandler;

@AutoConfiguration
@Import(GlobalExceptionHandler.class)
public class CommonCoreAutoConfiguration {
}