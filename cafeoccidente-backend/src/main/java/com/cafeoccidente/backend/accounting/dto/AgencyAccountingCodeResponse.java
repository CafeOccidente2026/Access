package com.cafeoccidente.backend.accounting.dto;

/** Codigos contables de una agencia activa; complete = puede contabilizarse. */
public record AgencyAccountingCodeResponse(Long agencyId, String agencyName, String fileAgencyName, Integer costCenter,
        Integer subCostCenter, Integer sellerCode, Integer cityCode, Integer warehouseCode, String voucherType,
        Integer voucherCode, Integer supportVoucherCode, String sequenceSixAccount, String sequenceSixDescription,
        boolean complete) {
}
