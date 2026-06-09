package com.chipswu.common.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云 OSS 配置类
 *
 * @author WuJiaJun
 */
@Configuration
@ConditionalOnClass(OSS.class)
@ConfigurationProperties(prefix = "aliyun.oss")
@ConditionalOnProperty(
        prefix = "aliyun.oss",
        name = {"endpoint", "public-endpoint", "access-key-id", "access-key-secret", "bucket-name", "region"})
@Data
public class OssClientConfig {

    /**
     * 上传节点（生成环境时为内网节点，其余时候为公网节点）
     */
    private String endpoint;

    /**
     * 外网节点
     */
    private String publicEndpoint;

    /**
     * 操作账号 ID
     */
    private String accessKeyId;

    /**
     * 操作账号秘钥
     */
    private String accessKeySecret;

    /**
     * 桶名称
     */
    private String bucketName;

    /**
     * 地域
     */
    private String region;

    /**
     * 初始化 oss 客户端
     *
     * @return 初始化完毕的客户端
     */
    @Bean
    public OSS ossClient() {
        // 创建凭证提供者
        DefaultCredentialProvider provider = new DefaultCredentialProvider(accessKeyId, accessKeySecret);
        // 配置客户端参数
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        // 显式声明使用V4签名算法
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        // 初始化OSS客户端
        return OSSClientBuilder.create()
                .credentialsProvider(provider)
                .clientConfiguration(clientBuilderConfiguration)
                .region(region)
                .endpoint(endpoint)
                .build();
    }
}
