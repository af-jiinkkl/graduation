package com.example.demo.service.impl;

import com.example.demo.dto.TicketStatisticsDto;
import com.example.demo.mapper.TicketStatisticsMapper;
import com.example.demo.service.TicketStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketStatisticsServiceImpl implements TicketStatisticsService {
    
    @Autowired
    private TicketStatisticsMapper ticketStatisticsMapper;
    
    @Override
    public List<TicketStatisticsDto> getTicketStatistics(String concertName) {
        return ticketStatisticsMapper.selectTicketStatistics(concertName);
    }
    
    @Override
    public List<TicketStatisticsDto> getAllTicketStatistics() {
        return ticketStatisticsMapper.selectTicketStatistics(null);
    }
}
