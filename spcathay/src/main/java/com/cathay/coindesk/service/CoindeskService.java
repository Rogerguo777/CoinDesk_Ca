package com.cathay.coindesk.service;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.cathay.coindesk.dto.CoinDeskResponse;
import com.cathay.coindesk.dto.TransformedApiResponse;
import com.cathay.coindesk.dto.CoinDeskResponse.CurrencyInfo;
import com.cathay.coindesk.model.Currency;
import com.cathay.coindesk.repository.CurrencyRepository;

@Service
public class CoindeskService {

	@Autowired
	private CurrencyRepository currencyRepository;

	private final String COINDESK_URL = "https://kengp3.github.io/blog/coindesk.json";

	// get original data, transfer to object
	@Cacheable("coindesk")
	public CoinDeskResponse callOriginalApi() {
		RestTemplate restTemplate = new RestTemplate();
		return restTemplate.getForObject(COINDESK_URL, CoinDeskResponse.class);
	}

	public TransformedApiResponse getTransformedData() {
		CoinDeskResponse originalData = callOriginalApi(); 
		String formattedTime = ""; // time format, ISO -> yyyy/MM/dd HH:mm:ss
		try {
			ZonedDateTime zdt = ZonedDateTime.parse(originalData.getTime().getUpdatedISO());
			formattedTime = zdt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
		} catch (Exception e) {
			formattedTime = originalData.getTime().getUpdated(); // Time form updated
			System.out.println("TimeInfo is formatted already." + e.getMessage());
		}
		
		List<TransformedApiResponse.CurrencyDetail> detailList = new ArrayList<>(); // transform currency

		// get Chinese name from SQL, add info to dataList
		if (originalData.getBpi() != null) {
			originalData.getBpi().forEach((key, info) -> {
				Optional<Currency> currencyOpt = currencyRepository.findById(info.getCode());
				String chineseName = currencyOpt.map(Currency::getChineseName).orElse("未知幣別");

				detailList.add(TransformedApiResponse.CurrencyDetail.builder().code(info.getCode())
						.chineseName(chineseName).rate(info.getRate()).build());
			});
		}
		return TransformedApiResponse.builder().updateTime(formattedTime).details(detailList).build();
	}
}
