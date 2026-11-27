package com.spotfinder.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BankType
{
	BANK("Bank"),
	DEPOSIT_BOX("Deposit Box"),
	NONE("No nearby bank");

	private final String displayName;
}
