package com.sky.service;

import com.sky.dto.DataOverViewQueryDTO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

public interface ReportService {
    TurnoverReportVO turnover(LocalDate begin, LocalDate end);

    UserReportVO userStatistic(LocalDate begin, LocalDate end);
}
