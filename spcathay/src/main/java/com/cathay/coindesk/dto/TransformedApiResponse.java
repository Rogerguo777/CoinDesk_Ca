package com.cathay.coindesk.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder // TransformedApiResponse.builder().updateTime(formattedTime).details(detailList).build();

public class TransformedApiResponse {
	private String updateTime; // 格式化後的時間
	private List<CurrencyDetail> details;

	@Data
	@Builder
	public static class CurrencyDetail {
		private String code;
		private String chineseName; // 加入中文名稱
		private String rate;
	}

}
