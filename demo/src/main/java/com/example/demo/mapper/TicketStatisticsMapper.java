package com.example.demo.mapper;

import com.example.demo.dto.TicketStatisticsDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketStatisticsMapper {
    
    /**
     * 查询电子票统计数据
     * @param concertName 演唱会名称（可选）
     * @return 统计列表
     */
    @Select("<script>" +
            "SELECT " +
            "  c.name AS concertName, " +
            "  SUM(f.total_inventory) AS totalTickets, " +
            "  SUM(f.sold_quantity) AS soldTickets, " +
            "  (SELECT IFNULL(SUM(of2.quantity), 0) FROM `order` o " +
            "   JOIN order_fare of2 ON o.id = of2.order_id " +
            "   JOIN fare f2 ON of2.fare_id = f2.id " +
            "   WHERE f2.venue_id = c.id AND o.status = 6) AS checkedTickets, " +
            "  (SELECT IFNULL(SUM(o.amount), 0) FROM `order` o " +
            "   JOIN order_fare of3 ON o.id = of3.order_id " +
            "   JOIN fare f3 ON of3.fare_id = f3.id " +
            "   WHERE f3.venue_id = c.id AND o.status IN (1, 6)) AS totalSales " +
            "FROM concert c " +
            "JOIN fare f ON c.id = f.venue_id " +
            "<where>" +
            "  <if test='concertName != null and concertName != \"\"'>" +
            "    c.name LIKE CONCAT('%', #{concertName}, '%')" +
            "  </if>" +
            "</where>" +
            "GROUP BY c.id, c.name " +
            "ORDER BY c.date DESC" +
            "</script>")
    List<TicketStatisticsDto> selectTicketStatistics(@Param("concertName") String concertName);
}
