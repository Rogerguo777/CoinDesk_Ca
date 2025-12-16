package com.cathay.coindesk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cathay.coindesk.model.Currency;
import com.cathay.coindesk.repository.CurrencyRepository;
import com.cathay.coindesk.service.CoindeskService;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SpcathayApplicationTests {
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private CoindeskService coindeskService;
	@Autowired
	private CurrencyRepository currencyRepository;
	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void testCallOriginalApi() {
		var result = coindeskService.callOriginalApi();
		System.out.println("Original API Result: " + result);
		assert result.getBpi().containsKey("USD");
	}

	@Test
	void testTransformedData() throws Exception {
		currencyRepository.save(new Currency("USD", "美金"));

		mockMvc.perform(get("/api/coindesk/transformed")).andDo(print()).andExpect(status().isOk());

	}

	@Test
	void testCurrencyCRUD() throws Exception {
		Currency newCurrency = new Currency("JPY", "日幣");

		// Create testing
		mockMvc.perform(post("/api/currency").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newCurrency))).andDo(print()).andExpect(status().isOk());

		// Read testing
		mockMvc.perform(get("/api/currency")).andDo(print()).andExpect(status().isOk());

		// Update testing
		newCurrency.setChineseName("日圓");
		mockMvc.perform(put("/api/currency/JPY").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newCurrency))).andDo(print()).andExpect(status().isOk());

		// Delete testing
		mockMvc.perform(delete("/api/currency/JPY")).andDo(print()).andExpect(status().isOk());
	}

	@Test
	void testGetCurrencyByCode() throws Exception {
		currencyRepository.save(new Currency("EUR", "歐元"));

		mockMvc.perform(get("/api/currency/EUR")).andDo(print()).andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("EUR")).andExpect(jsonPath("$.chineseName").value("歐元"));

		mockMvc.perform(get("/api/currency/NTD")).andDo(print()).andExpect(status().isNotFound()); // 404

	}

}
