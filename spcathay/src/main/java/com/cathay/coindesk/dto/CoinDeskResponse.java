package com.cathay.coindesk.dto;

import java.util.Map;

import lombok.Data;

// 外部Data <key,info>
@Data
public class CoinDeskResponse {
	private Timeinfo time;
	private Map<String, CurrencyInfo> bpi;

	@Data
	public static class Timeinfo {
		private String updated;
		private String updatedISO;
	}

	@Data
	public static class CurrencyInfo {
		private String code;
		private String rate; // 外部 API 匯率可能會是字串(包含逗號)
		private float rate_float;

	}
}
