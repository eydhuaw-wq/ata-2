package com.ata.workmanagement.service;

import com.ata.workmanagement.dto.DashboardResponse;

public interface DashboardService {

	DashboardResponse getSummary(String email);
}