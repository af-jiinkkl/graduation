package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.Order;
import com.example.demo.entity.QrCode;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.QrCodeMapper;
import com.example.demo.service.ETicketService;
import com.example.demo.service.QRCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 电子票服务实现类
 */
@Service
public class ETicketServiceImpl implements ETicketService {
    
    private static final Logger logger = LoggerFactory.getLogger(ETicketServiceImpl.class);
    
    @Autowired
    private QrCodeMapper qrCodeMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private QRCodeService qrCodeService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QrCode generateETicket(Integer orderId) {
        // 验证订单是否存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 验证订单状态（只有已支付的订单才能生成电子票）
        if (order.getStatus() != 1) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        // 检查是否已经生成过电子票
        LambdaQueryWrapper<QrCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QrCode::getOrderId, orderId);
        Long existingCount = qrCodeMapper.selectCount(wrapper);
        if (existingCount > 0) {
            logger.info("订单已存在电子票，订单ID: {}", orderId);
            return qrCodeMapper.selectOne(wrapper.last("LIMIT 1"));
        }
        
        // 查询订单包含的票档信息
        List<com.example.demo.entity.OrderFare> orderFares = orderFareMapper.selectList(
            new LambdaQueryWrapper<com.example.demo.entity.OrderFare>().eq(com.example.demo.entity.OrderFare::getOrderId, orderId)
        );
        
        QrCode lastQrCode = null;
        
        // 遍历所有票档，根据数量生成对应数量的电子票
        for (com.example.demo.entity.OrderFare orderFare : orderFares) {
            int quantity = orderFare.getQuantity() != null ? orderFare.getQuantity() : 0;
            for (int i = 0; i < quantity; i++) {
                // 生成唯一票号
                String ticketNo = generateTicketNo();
                
                // 构造加密数据（包含订单ID、票号、生成时间）
                String ticketData = String.format("ORDER:%d|TICKET:%s|TIME:%s", 
                    orderId, ticketNo, LocalDateTime.now().toString());
                
                // 加密数据
                String encryptedData = qrCodeService.encrypt(ticketData);
                
                // 创建电子票记录
                QrCode qrCode = new QrCode();
                qrCode.setOrderId(orderId);
                qrCode.setQrcodeContent(encryptedData);
                qrCode.setUrl("/tickets/" + ticketNo + ".png"); // 二维码图片路径
                qrCode.setCreateTime(LocalDateTime.now());
                qrCode.setStatus(0); // 0-未使用
                
                qrCodeMapper.insert(qrCode);
                lastQrCode = qrCode;
                
                logger.info("电子票生成成功，订单ID: {}, 票号: {}, 票档ID: {}", orderId, ticketNo, orderFare.getFareId());
            }
        }
        
        return lastQrCode;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean verifyETicket(String qrcodeContent, Integer verifierId) {
        try {
            // 解密二维码内容
            String decryptedData = qrCodeService.decrypt(qrcodeContent);
            
            // 解析数据
            String[] parts = decryptedData.split("\\|");
            if (parts.length != 3) {
                throw new BusinessException(ErrorCode.INVALID_PARAM);
            }
            
            Integer orderId = Integer.parseInt(parts[0].split(":")[1]);
            String ticketNo = parts[1].split(":")[1];
            
            // 查询电子票
            LambdaQueryWrapper<QrCode> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(QrCode::getOrderId, orderId)
                   .eq(QrCode::getQrcodeContent, qrcodeContent);
            QrCode qrCode = qrCodeMapper.selectOne(wrapper);
            
            if (qrCode == null) {
                logger.warn("电子票不存在，订单ID: {}", orderId);
                throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
            }
            
            // 验证订单状态
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
            }
            
            if (order.getStatus() != 1) {
                logger.warn("订单状态不正确，无法核销，订单ID: {}, 状态: {}", orderId, order.getStatus());
                throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
            }
            
            // 验证电子票状态
            if (qrCode.getStatus() != null && qrCode.getStatus() == 1) {
                logger.warn("电子票已核销，无法重复核销，订单ID: {}, 票号: {}", orderId, ticketNo);
                throw new BusinessException(400, "该电子票已核销");
            }
            
            // 更新电子票状态为已核销
            qrCode.setStatus(1);
            qrCodeMapper.updateById(qrCode);
            
            // 检查该订单下是否所有电子票都已核销
            LambdaQueryWrapper<QrCode> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(QrCode::getOrderId, orderId);
            Long totalCount = qrCodeMapper.selectCount(countWrapper);
            
            countWrapper.eq(QrCode::getStatus, 1);
            Long usedCount = qrCodeMapper.selectCount(countWrapper);
            
            if (totalCount > 0 && totalCount.equals(usedCount)) {
                // 如果所有票都已核销，更新订单状态为已核销（6）
                order.setStatus(6);
                order.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(order);
                logger.info("订单下所有电子票已核销，更新订单状态为已核销，订单ID: {}", orderId);
            }
            
            // TODO: 记录核销记录到 verification_record 表
            // 这里需要创建 VerificationRecord 实体和 Mapper
            
            logger.info("电子票核销成功，订单ID: {}, 票号: {}, 核销员ID: {}", orderId, ticketNo, verifierId);
            
            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("电子票核销失败", e);
            throw new BusinessException(ErrorCode.TICKET_VERIFY_FAILED);
        }
    }
    
    @Override
    public List<QrCode> getETicketsByOrderId(Integer orderId) {
        LambdaQueryWrapper<QrCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QrCode::getOrderId, orderId);
        return qrCodeMapper.selectList(wrapper);
    }
    
    @Autowired
    private com.example.demo.mapper.FareMapper fareMapper;
    
    @Autowired
    private com.example.demo.mapper.ConcertMapper concertMapper;
    
    @Autowired
    private com.example.demo.mapper.VenueMapper venueMapper;

    @Autowired
    private com.example.demo.mapper.OrderUserMapper orderUserMapper;

    @Autowired
    private com.example.demo.mapper.OrderFareMapper orderFareMapper;

    @Override
    public List<QrCode> getETicketsByUserId(Integer userId) {
        // 1. 查询用户关联的所有订单ID
        LambdaQueryWrapper<com.example.demo.entity.OrderUser> orderUserWrapper = new LambdaQueryWrapper<>();
        orderUserWrapper.eq(com.example.demo.entity.OrderUser::getUserId, userId);
        List<com.example.demo.entity.OrderUser> orderUsers = orderUserMapper.selectList(orderUserWrapper);
        
        if (orderUsers.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        List<Integer> orderIds = orderUsers.stream()
            .map(com.example.demo.entity.OrderUser::getOrderId)
            .collect(java.util.stream.Collectors.toList());
            
        // 2. 查询这些订单中状态为已支付（1）或已核销（6）的订单ID
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.in(Order::getId, orderIds)
                    .in(Order::getStatus, java.util.Arrays.asList(1, 6));
        List<Order> validOrders = orderMapper.selectList(orderWrapper);
        
        if (validOrders.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        List<Integer> validOrderIds = validOrders.stream()
            .map(Order::getId)
            .collect(java.util.stream.Collectors.toList());
            
        // 3. 查询这些订单的电子票
        LambdaQueryWrapper<QrCode> qrCodeWrapper = new LambdaQueryWrapper<>();
        qrCodeWrapper.in(QrCode::getOrderId, validOrderIds)
                     .orderByDesc(QrCode::getCreateTime);
                     
        List<QrCode> qrCodes = qrCodeMapper.selectList(qrCodeWrapper);
        return qrCodes != null ? qrCodes : java.util.Collections.emptyList();
    }

    @Override
    public com.example.demo.dto.ETicketDto getETicketDetail(Integer ticketId) {
        // 查询电子票
        QrCode qrCode = qrCodeMapper.selectById(ticketId);
        if (qrCode == null) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
        }
        
        // 查询订单
        Order order = orderMapper.selectById(qrCode.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 查询票档
        List<com.example.demo.entity.OrderFare> orderFares = orderFareMapper.selectList(
            new LambdaQueryWrapper<com.example.demo.entity.OrderFare>().eq(com.example.demo.entity.OrderFare::getOrderId, order.getId())
        );
        com.example.demo.entity.Fare fare = null;
        if (!orderFares.isEmpty()) {
            fare = fareMapper.selectById(orderFares.get(0).getFareId());
        }
        
        // 查询演唱会
        // 注意：fare.getVenueId() 实际上存储的是 concertId
        com.example.demo.entity.Concert concert = null;
        if (fare != null && fare.getVenueId() != null) {
            concert = concertMapper.selectById(fare.getVenueId());
        }
        
        // 查询场馆
        com.example.demo.entity.Venue venue = null;
        if (concert != null && concert.getVenueId() != null) {
             venue = venueMapper.selectById(concert.getVenueId());
        }
        
        com.example.demo.dto.ETicketDto dto = new com.example.demo.dto.ETicketDto();
        dto.setTicketId(qrCode.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setConcertTitle(concert != null ? concert.getName() : "未知演唱会");
        dto.setVenueName(venue != null ? venue.getName() : "未知场馆");
        dto.setVenueAddress(venue != null ? venue.getPosition() : "未知地址");
        dto.setStartTime(concert != null ? concert.getDate() : null);
        dto.setFareName(fare != null ? fare.getName() : "未知票档");
        dto.setQrcodeContent(qrCode.getQrcodeContent());
        
        // 解析票号
        String ticketNo = "UNKNOWN";
        if (qrCode.getUrl() != null && qrCode.getUrl().contains("/tickets/")) {
             ticketNo = qrCode.getUrl().replace("/tickets/", "").replace(".png", "");
        }
        dto.setTicketNo(ticketNo);
        
        // 状态映射：使用电子票自身的状态
        dto.setStatus(qrCode.getStatus() != null ? qrCode.getStatus() : 0);
        // 附带订单状态，前端据此判断电子票是否已失效（退款/取消）
        dto.setOrderStatus(order.getStatus());

        return dto;
    }

    @Override
    public boolean isTicketOwner(Integer ticketId, Integer userId) {
        QrCode qrCode = qrCodeMapper.selectById(ticketId);
        if (qrCode == null) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND);
        }

        Long count = orderUserMapper.selectCount(
            new LambdaQueryWrapper<com.example.demo.entity.OrderUser>()
                .eq(com.example.demo.entity.OrderUser::getOrderId, qrCode.getOrderId())
                .eq(com.example.demo.entity.OrderUser::getUserId, userId)
        );
        return count != null && count > 0;
    }
    
    /**
     * 生成唯一票号
     */
    private String generateTicketNo() {
        return "TKT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
