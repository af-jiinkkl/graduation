package com.example.demo.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.common.ErrorCode;
import com.example.demo.common.Result;
import com.example.demo.entity.QrCode;
import com.example.demo.exception.BusinessException;
import com.example.demo.service.ETicketService;
import com.example.demo.service.OrderService;
import com.example.demo.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * 电子票 API 控制器
 */
@RestController
@RequestMapping("/tickets")
public class ETicketController {
    
    @Autowired
    private ETicketService eTicketService;
    
    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private OrderService orderService;

    /**
     * 是否管理员或核销员（可以查看任意订单的电子票）
     */
    private boolean isStaff() {
        return StpUtil.hasRole("admin") || StpUtil.hasRole("verifier");
    }
    
    /**
     * 查询用户的电子票列表
     * 
     * @param orderId 订单ID（可选）
     * @return 电子票列表
     */
    @GetMapping
    public Result<List<com.example.demo.dto.ETicketDto>> getETickets(@RequestParam(required = false) Integer orderId) {
        // 验证用户登录
        StpUtil.checkLogin();
        Integer userId = StpUtil.getLoginIdAsInt();
        
        List<QrCode> tickets;
        if (orderId != null) {
            // 非管理员/核销员必须校验订单归属，防止越权查看他人电子票
            if (!isStaff()) {
                orderService.getOrderDetail(orderId, userId);
            }
            // 查询指定订单的电子票
            tickets = eTicketService.getETicketsByOrderId(orderId);
        } else {
            // 查询当前用户的所有电子票
            tickets = eTicketService.getETicketsByUserId(userId);
        }
        
        // 转换为 DTO
        List<com.example.demo.dto.ETicketDto> dtos = tickets.stream().map(ticket -> {
            return eTicketService.getETicketDetail(ticket.getId());
        }).collect(java.util.stream.Collectors.toList());
        
        return Result.success(dtos);
    }
    
    /**
     * 获取电子票详情
     * 
     * @param ticketId 电子票ID
     * @return 电子票信息
     */
    @GetMapping("/{ticketId}")
    public Result<com.example.demo.dto.ETicketDto> getETicketDetail(@PathVariable Integer ticketId) {
        // 验证用户登录
        StpUtil.checkLogin();
        Integer userId = StpUtil.getLoginIdAsInt();
        if (!isStaff() && !eTicketService.isTicketOwner(ticketId, userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        com.example.demo.dto.ETicketDto ticket = eTicketService.getETicketDetail(ticketId);
        return Result.success(ticket);
    }
    
    /**
     * 获取电子票二维码图片
     * 
     * @param ticketId 电子票ID
     * @return 二维码图片（PNG格式）
     */
    @GetMapping(value = "/{ticketId}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] getQRCodeImage(@PathVariable Integer ticketId) {
        // 验证用户登录
        StpUtil.checkLogin();
        Integer userId = StpUtil.getLoginIdAsInt();
        if (!isStaff() && !eTicketService.isTicketOwner(ticketId, userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        try {
            // 查询电子票
            com.example.demo.dto.ETicketDto ticket = eTicketService.getETicketDetail(ticketId);
            
            // 生成二维码图片
            BufferedImage qrCodeImage = qrCodeService.generateQRCode(
                ticket.getQrcodeContent(), 
                300, 
                300
            );
            
            // 将图片转换为字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrCodeImage, "PNG", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("生成二维码图片失败", e);
        }
    }
    
    /**
     * 核销电子票
     * 
     * @param qrcodeContent 二维码内容（加密）
     * @return 核销结果
     */
    @PostMapping("/verify")
    public Result<Boolean> verifyETicket(@RequestBody VerifyRequest request) {
        // 验证用户登录，并校验核销员/管理员角色
        StpUtil.checkLogin();
        if (!isStaff()) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "需要核销员或管理员权限");
        }

        Integer verifierId = StpUtil.getLoginIdAsInt();
        boolean result = eTicketService.verifyETicket(request.getQrcodeContent(), verifierId);
        
        return Result.success(result);
    }
    
    /**
     * 核销请求
     */
    public static class VerifyRequest {
        private String qrcodeContent;
        
        public String getQrcodeContent() {
            return qrcodeContent;
        }
        
        public void setQrcodeContent(String qrcodeContent) {
            this.qrcodeContent = qrcodeContent;
        }
    }
}
