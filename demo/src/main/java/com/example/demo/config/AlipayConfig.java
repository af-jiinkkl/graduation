package com.example.demo.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.CertAlipayRequest;
import com.alipay.api.DefaultAlipayClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * 支付宝配置类
 */
@Configuration
public class AlipayConfig {

    private static final Logger logger = LoggerFactory.getLogger(AlipayConfig.class);

    @Value("${alipay.app-id}")
    private String appId;
    
    @Value("${alipay.private-key}")
    private String privateKey;
    
    @Value("${alipay.public-key}")
    private String publicKey;
    
    @Value("${alipay.gateway-url}")
    private String gatewayUrl;
    
    @Value("${alipay.format}")
    private String format;
    
    @Value("${alipay.charset}")
    private String charset;
    
    @Value("${alipay.sign-type}")
    private String signType;
    
    @Value("${alipay.notify-url}")
    private String notifyUrl;
    
    @Value("${alipay.return-url}")
    private String returnUrl;

    @Value("${alipay.websocket-host:}")
    private String websocketHost;

    @Value("${alipay.auth-callback-url:}")
    private String authCallbackUrl;

    @Value("${alipay.encrypt-type:}")
    private String encryptType;

    @Value("${alipay.encrypt-key:}")
    private String encryptKey;
    
    // 证书模式配置（可选）
    @Value("${alipay.app-cert-path:}")
    private String appCertPath;
    
    @Value("${alipay.alipay-public-cert-path:}")
    private String alipayPublicCertPath;
    
    @Value("${alipay.alipay-root-cert-path:}")
    private String alipayRootCertPath;

    // 解析后的实际文件路径（classpath 证书会被复制到临时文件）
    private String resolvedAppCertPath;
    private String resolvedAlipayPublicCertPath;
    private String resolvedAlipayRootCertPath;

    @Bean
    public AlipayClient alipayClient() {
        // 解析证书路径：支持本机文件路径、相对路径以及 classpath:certs/xxx.crt
        String appCert = resolveCertPath(appCertPath, "应用公钥证书");
        String alipayPublicCert = resolveCertPath(alipayPublicCertPath, "支付宝公钥证书");
        String alipayRootCert = resolveCertPath(alipayRootCertPath, "支付宝根证书");

        // 记录解析后的路径，供回调验签等场景使用
        this.resolvedAppCertPath = appCert;
        this.resolvedAlipayPublicCertPath = alipayPublicCert;
        this.resolvedAlipayRootCertPath = alipayRootCert;

        // 三张证书都能找到时才使用证书模式
        if (isNotBlank(appCert) && isNotBlank(alipayPublicCert) && isNotBlank(alipayRootCert)) {
            try {
                CertAlipayRequest certReq = new CertAlipayRequest();
                certReq.setServerUrl(gatewayUrl);
                certReq.setAppId(appId);
                certReq.setPrivateKey(privateKey);
                certReq.setFormat(format);
                certReq.setCharset(charset);
                certReq.setSignType(signType);
                certReq.setCertPath(appCert);
                certReq.setAlipayPublicCertPath(alipayPublicCert);
                certReq.setRootCertPath(alipayRootCert);
                // CertAlipayRequest 不支持直接设置加密密钥，如需加密请使用非证书模式或检查 SDK 版本
                // 新版本 SDK 中可能没有 setEncryptKey，需要检查使用的 SDK 版本
                // 这里先注释掉，避免编译错误，待确认 SDK 版本后再处理
                /*
                if (isNotBlank(encryptType) && isNotBlank(encryptKey)) {
                    // certReq.setEncryptType(encryptType);
                    // certReq.setEncryptKey(encryptKey);
                }
                */
                AlipayClient client = new DefaultAlipayClient(certReq);
                logger.info("支付宝客户端已使用证书模式初始化，应用证书: {}", appCert);
                return client;
            } catch (Exception e) {
                // 证书损坏或路径不可用时不再中断启动，退回公钥模式，保证系统能正常运行
                logger.error("初始化支付宝证书客户端失败，将退回公钥模式: {}", e.getMessage(), e);
            }
        }
        // 公钥模式（默认）
        logger.info("支付宝客户端使用公钥模式初始化");
        return new DefaultAlipayClient(
            gatewayUrl,
            appId,
            privateKey,
            format,
            charset,
            publicKey,
            signType
        );
    }
    
    /**
     * 解析证书路径，按以下顺序尝试：
     * 1. classpath: 前缀（随 jar 打包，换电脑也能用）
     * 2. 本机绝对/相对文件路径
     * 3. 相对路径找不到时，再按 classpath 资源查找
     *
     * @return 可供支付宝 SDK 读取的绝对文件路径；找不到时返回 null
     */
    private String resolveCertPath(String configuredPath, String desc) {
        if (!isNotBlank(configuredPath)) {
            return null;
        }
        String path = configuredPath.trim();
        if (path.startsWith("classpath:")) {
            return copyClasspathResourceToTemp(path.substring("classpath:".length()), desc);
        }
        File file = new File(path);
        if (file.isFile()) {
            return file.getAbsolutePath();
        }
        if (!file.isAbsolute()) {
            String fromClasspath = copyClasspathResourceToTemp(path, desc);
            if (fromClasspath != null) {
                return fromClasspath;
            }
        }
        logger.warn("{}不存在: {}，证书模式将不可用", desc, configuredPath);
        return null;
    }

    /**
     * 将 classpath 中的证书复制到临时文件（支付宝 SDK 只接受文件路径）
     */
    private String copyClasspathResourceToTemp(String location, String desc) {
        ClassPathResource resource = new ClassPathResource(location);
        if (!resource.exists()) {
            logger.warn("{}在 classpath 中不存在: {}", desc, location);
            return null;
        }
        try {
            File tempFile = File.createTempFile("alipay-cert-", ".crt");
            tempFile.deleteOnExit();
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return tempFile.getAbsolutePath();
        } catch (Exception e) {
            logger.error("读取{}失败: {}", desc, location, e);
            return null;
        }
    }

    // Getters

    public String getAppId() {
        return appId;
    }
    
    public String getPrivateKey() {
        return privateKey;
    }
    
    public String getPublicKey() {
        return publicKey;
    }
    
    public String getGatewayUrl() {
        return gatewayUrl;
    }
    
    public String getFormat() {
        return format;
    }
    
    public String getCharset() {
        return charset;
    }
    
    public String getSignType() {
        return signType;
    }
    
    public String getNotifyUrl() {
        return notifyUrl;
    }
    
    public String getReturnUrl() {
        return returnUrl;
    }

    public String getWebsocketHost() {
        return websocketHost;
    }

    public String getAuthCallbackUrl() {
        return authCallbackUrl;
    }

    public String getEncryptType() {
        return encryptType;
    }

    public String getEncryptKey() {
        return encryptKey;
    }
    
    public String getAlipayPublicCertPath() {
        return isNotBlank(resolvedAlipayPublicCertPath) ? resolvedAlipayPublicCertPath : alipayPublicCertPath;
    }

    public String getAlipayRootCertPath() {
        return isNotBlank(resolvedAlipayRootCertPath) ? resolvedAlipayRootCertPath : alipayRootCertPath;
    }

    public String getAppCertPath() {
        return isNotBlank(resolvedAppCertPath) ? resolvedAppCertPath : appCertPath;
    }
    
    private static boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
