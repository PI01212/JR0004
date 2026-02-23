package com.system.utils;

import com.aliyun.oss.*;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Date;

public class AliOssUtil {

    private static final Logger log = LoggerFactory.getLogger(AliOssUtil.class);

    // Endpoint以华东1（杭州）为例，其它Region请按实际情况填写。
    private static final String ENDPOINT = "oss-cn-beijing.aliyuncs.com";
    // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
    //EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
    private static final String ACCESS_KEY_ID = "xxx";
    private static final String ACCESS_KEY_SECRET = "xxx";
    // 填写Bucket名称，例如examplebucket。status
    private static final String BUCKET_NAME = "luntan-bucket";

    /**
     * 创建OSS客户端实例
     */
    private static OSS createOssClient() {
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        return new OSSClientBuilder().build(ENDPOINT, ACCESS_KEY_ID, ACCESS_KEY_SECRET);
    }

    public static String uploadFile(String objectName, InputStream in) throws Exception {
        OSS ossClient = createOssClient();
        String url = "";
        try {
            // 创建PutObjectRequest对象。
            PutObjectRequest putObjectRequest = new PutObjectRequest(BUCKET_NAME, objectName, in);
            // 上传字符串。
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            url = "https://" + BUCKET_NAME + "." + ENDPOINT.substring(ENDPOINT.lastIndexOf("/") + 1) + "/" + objectName;
            log.info("文件上传OSS成功: {}", url);
        } catch (OSSException oe) {
            log.error("OSS异常 - Error Message: {}, Error Code: {}, Request ID: {}, Host ID: {}",
                    oe.getErrorMessage(), oe.getErrorCode(), oe.getRequestId(), oe.getHostId());
            throw new Exception("文件上传失败: " + oe.getErrorMessage());
        } catch (ClientException ce) {
            log.error("客户端异常 - Error Message: {}", ce.getMessage());
            throw new Exception("文件上传失败: " + ce.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return url;
    }

    /**
     * 从OSS下载文件
     * @param objectName 文件名
     * @return 文件输入流，如果文件不存在返回null
     */
    public static InputStream downloadFile(String objectName) {
        OSS ossClient = createOssClient();
        try {
            // 检查文件是否存在
            boolean exists = ossClient.doesObjectExist(BUCKET_NAME, objectName);
            if (!exists) {
                log.warn("OSS文件不存在: {}", objectName);
                return null;
            }

            // 获取文件
            OSSObject ossObject = ossClient.getObject(BUCKET_NAME, objectName);
            log.info("文件下载成功: {}", objectName);
            return ossObject.getObjectContent();

        } catch (OSSException oe) {
            log.error("OSS异常 - Error Message: {}, Error Code: {}, Request ID: {}, Host ID: {}",
                    oe.getErrorMessage(), oe.getErrorCode(), oe.getRequestId(), oe.getHostId());
            return null;
        } catch (ClientException ce) {
            log.error("客户端异常 - Error Message: {}", ce.getMessage());
            return null;
        } finally {
            // 注意：这里不能关闭ossClient，因为返回的InputStream依赖于OSS连接
            // 调用者需要在用完InputStream后手动关闭OSS客户端
        }
    }

    /**
     * 检查文件是否存在
     */
    public static boolean fileExists(String objectName) {
        OSS ossClient = createOssClient();
        try {
            boolean exists = ossClient.doesObjectExist(BUCKET_NAME, objectName);
            log.debug("检查文件存在性: {} -> {}", objectName, exists);
            return exists;
        } catch (Exception e) {
            log.error("检查文件存在性失败: {}", objectName, e);
            return false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 生成预签名下载URL（推荐使用）
     * @param objectName 文件名
     * @param expirationMinutes 过期时间（分钟）
     * @return 预签名URL
     */
    public static String generatePresignedUrl(String objectName, int expirationMinutes) {
        OSS ossClient = createOssClient();
        try {
            // 检查文件是否存在
            boolean exists = ossClient.doesObjectExist(BUCKET_NAME, objectName);
            if (!exists) {
                log.warn("生成预签名URL失败，文件不存在: {}", objectName);
                return null;
            }

            // 设置URL过期时间
            Date expiration = new Date(System.currentTimeMillis() + expirationMinutes * 60 * 1000);

            // 生成预签名URL
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(BUCKET_NAME, objectName);
            request.setExpiration(expiration);

            URL url = ossClient.generatePresignedUrl(request);
            String presignedUrl = url.toString();

            log.info("生成预签名URL成功: {} -> {}", objectName, presignedUrl);
            return presignedUrl;

        } catch (OSSException oe) {
            log.error("OSS异常 - Error Message: {}, Error Code: {}, Request ID: {}, Host ID: {}",
                    oe.getErrorMessage(), oe.getErrorCode(), oe.getRequestId(), oe.getHostId());
            return null;
        } catch (ClientException ce) {
            log.error("客户端异常 - Error Message: {}", ce.getMessage());
            return null;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 生成预签名下载URL（默认1小时过期）
     */
    public static String generatePresignedUrl(String objectName) {
        return generatePresignedUrl(objectName, 60); // 默认1小时
    }

    /**
     * 关闭OSS客户端（用于下载后清理资源）
     */
    public static void shutdownOssClient(OSS ossClient) {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }
}