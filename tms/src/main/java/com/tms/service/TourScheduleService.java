package com.tms.service;

import java.util.List;

import com.tms.dto.tourpackage.TourScheduleRequest;
import com.tms.dto.tourpackage.TourScheduleResponse;

public interface TourScheduleService {
	TourScheduleResponse create(Long packageId, TourScheduleRequest request);
	List<TourScheduleResponse> listByPackage(Long packageId);
	TourScheduleResponse update(Long scheduleId, TourScheduleRequest request);
	void delete(Long scheduleId);
}
