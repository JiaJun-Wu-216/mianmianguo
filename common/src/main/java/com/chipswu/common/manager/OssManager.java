package com.chipswu.common.manager;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.chipswu.common.config.OssClientConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * OSS 对象存储管理器
 *
 * @author WuJiaJun
 */
@ConditionalOnClass(OSS.class)
@Component
@Slf4j
public class OssManager {

    @Resource
    private OssClientConfig ossClientConfig;

    @Resource
    private OSS ossClient;

    /**
     * 上传对象
     *
     * @param key  唯一键
     * @param file 文件
     * @return 上传结果
     */
    public PutObjectResult putObject(String key, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(ossClientConfig.getBucketName(),
                key, file);
        return ossClient.putObject(putObjectRequest);
    }

    /**
     * 上传文件到 OSS 并返回访问 URL
     *
     * @param key  OSS 对象键（完整路径）
     * @param file 要上传的文件
     * @return 文件的访问URL，失败返回null
     */
    public String uploadFile(String key, File file) {
        // 上传文件
        PutObjectResult result = putObject(key, file);
        if (result != null) {
            // 构建访问URL
            String url = getUrl(key);
            log.info("文件上传 OSS 成功: {} -> {}", file.getName(), url);
            return url;
        } else {
            log.error("文件上传 OSS 失败，返回结果为空");
            return null;
        }
    }

    /**
     * 获取访问地址
     *
     * @param key 文件完整路径（存储路径【不包含 bucketName】 + 文件名称【带文件类型】）
     * @return 访问地址
     */
    public String getUrl(String key) {
        // 确保 key 不以 / 开头，避免双斜杠
        String normalizedKey = key.startsWith("/")
                ? key.substring(1) : key;
        return String.format("https://%s.%s/%s",
                ossClientConfig.getBucketName(),
                ossClientConfig.getPublicEndpoint(),
                normalizedKey);
    }
}

