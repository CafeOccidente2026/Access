package com.cafeoccidente.backend.accounting.mapper;

import com.cafeoccidente.backend.accounting.dto.AccountingAccountResponse;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeResponse;
import com.cafeoccidente.backend.accounting.entity.AccountingAccount;
import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import java.util.LinkedHashMap;
import java.util.Map;

/** Entidades del contabilizado a respuestas, y su foto para el historial. */
public final class AccountingMapper {

    private AccountingMapper() {
    }

    public static AccountingAccountResponse toResponse(AccountingAccount a) {
        return new AccountingAccountResponse(a.getId(), a.getFile(), a.getType(), a.getSequence(), a.getConcept(),
                a.getDescription(), a.getAccount(), a.getDebitCredit(), a.getPaymentForm(), a.getIdNumberSource(),
                a.getCostCenterSource(), a.isWithProduct());
    }

    /** code null: la agencia todavia no tiene codigos. */
    public static AgencyAccountingCodeResponse toResponse(Agency agency, AgencyAccountingCode code) {
        AgencyAccountingCode c = code == null ? new AgencyAccountingCode() : code;
        return new AgencyAccountingCodeResponse(agency.getId(), agency.getName(), c.getFileAgencyName(),
                c.getCostCenter(), c.getSubCostCenter(), c.getSellerCode(), c.getCityCode(), c.getWarehouseCode(),
                c.getVoucherType(), c.getVoucherCode(), c.getSupportVoucherCode(), c.getSequenceSixAccount(),
                c.getSequenceSixDescription(), code != null && code.isComplete());
    }

    public static Map<String, String> snapshot(AccountingAccount a) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("concept", a.getConcept());
        m.put("description", a.getDescription());
        m.put("account", a.getAccount());
        m.put("debitCredit", a.getDebitCredit());
        m.put("paymentForm", a.getPaymentForm());
        return m;
    }

    public static Map<String, String> snapshot(AgencyAccountingCode c) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("fileAgencyName", c.getFileAgencyName());
        m.put("costCenter", String.valueOf(c.getCostCenter()));
        m.put("subCostCenter", String.valueOf(c.getSubCostCenter()));
        m.put("sellerCode", String.valueOf(c.getSellerCode()));
        m.put("cityCode", String.valueOf(c.getCityCode()));
        m.put("warehouseCode", String.valueOf(c.getWarehouseCode()));
        m.put("voucherType", c.getVoucherType());
        m.put("voucherCode", String.valueOf(c.getVoucherCode()));
        m.put("supportVoucherCode", String.valueOf(c.getSupportVoucherCode()));
        m.put("sequenceSixAccount", String.valueOf(c.getSequenceSixAccount()));
        m.put("sequenceSixDescription", String.valueOf(c.getSequenceSixDescription()));
        return m;
    }
}
