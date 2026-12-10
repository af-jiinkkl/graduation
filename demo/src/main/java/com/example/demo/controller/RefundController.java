package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.service.RefundService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;

import com.alibaba.excel.EasyExcel;
import com.example.demo.dto.RefundExportDto;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 退款控制器
 */
@RestController
@RequestMapping("/refunds")
@Validated
public class RefundController {
    
    @Autowired
    private RefundService refundService;
    
    /**
     * 导出退款列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportRefunds(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("退款申请列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<RefundExportDto> refunds = refundService.getAllRefundsForExport();
        EasyExcel.write(response.getOutputStream(), RefundExportDto.class).sheet("退款申请").doWrite(refunds);
    }
    
    /**
     * 管理员查询所有退款申请列表
     */
    @ApiOperation("获取所有退款申请")
    @GetMapping("/admin/all")
    @SaCheckRole("admin")
    public Result<IPage<RefundService.RefundDetail>> getAllRefunds(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        IPage<RefundService.RefundDetail> refunds = refundService.getAllRefunds(page, size, status);
        return Result.success(refunds);
    }
    
    /**
     * 获取退款详情
     */
    @ApiOperation("获取退款详情")
    @GetMapping("/admin/{orderId}")
    @SaCheckRole("admin")
    public Result<RefundService.RefundDetail> getRefundDetail(
            @PathVariable("orderId") Integer orderId) {
        RefundService.RefundDetail detail = refundService.getRefundDetail(orderId);
        return Result.success(detail);
    }
    
    /**
     * 管理员同意退款申请
     */
    @ApiOperation("同意退款")
    @PostMapping("/admin/{orderId}/approve")
    @SaCheckRole("admin")
    public Result<Void> approveRefund(
            @PathVariable Integer orderId,
            @RequestBody(required = false) ApproveRequest request) {
        String remark = request != null ? request.getRemark() : null;
        refundService.approveRefund(orderId, remark);
        return Result.success(null);
    }
    
    /**
     * 管理员拒绝退款申请
     */
    @ApiOperation("拒绝退款")
    @PostMapping("/admin/{orderId}/reject")
    @SaCheckRole("admin")
    public Result<Void> rejectRefund(
            @PathVariable Integer orderId,
            @RequestBody RejectRequest request) {
        refundService.rejectRefund(orderId, request.getRemark());
        return Result.success(null);
    }
    
    public static class ApproveRequest {
        private String remark;
        
        public String getRemark() {
            return remark;
        }
        
        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
    
    /**
     * 拒绝退款请求
     */
    public static class RejectRequest {
        @NotBlank(message = "拒绝原因不能为空")
        private String remark;
        
        public String getRemark() {
            return remark;
        }
        
        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}
