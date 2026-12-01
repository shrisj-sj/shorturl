package org.example.shortener.dto;

import org.example.shortener.repository.ClickEventRepository;

import java.util.List;

public record AnalyticsResponse(

        long totalClicks,
        List<ClickEventRepository.DayCount> daily,
        List<ClickEventRepository.LabelCount> devices,
        List<ClickEventRepository.LabelCount> browsers,
        List<ClickEventRepository.LabelCount> referrers
) { }
