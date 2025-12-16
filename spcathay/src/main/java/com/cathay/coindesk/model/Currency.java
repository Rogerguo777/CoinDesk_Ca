package com.cathay.coindesk.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="currency")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Currency {
	@Id
	@Column(name="code", unique=true, nullable=false)
	private String code; 
	
	@Column(name="chinese_name")
	private String chineseName;
	
	
}
