package com.cafeoccidente.backend.purchases.shared.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

/** 7-dic: remision y anuncio con las iniciales del punto, como en Access (YA0611, YA4556). */
class AgencyTest {

    private static Agency agency(String pointPrefix) {
        Agency agency = new Agency();
        agency.setName("Yacuanquer");
        agency.setPointPrefix(pointPrefix);
        return agency;
    }

    @Test
    void theRemissionIsThePointPrefixAndFourDigits() {
        assertThat(agency("YA").remissionNumber(611)).isEqualTo("YA0611");
        assertThat(agency("PÑ").remissionNumber(708)).isEqualTo("PÑ0708");
        assertThat(agency("STM").remissionNumber(651)).isEqualTo("STM0651");
        assertThat(agency("SA").remissionNumber(10000)).isEqualTo("SA10000");
    }

    @Test
    void theAnnouncementIsThePointPrefixAndTheNumberWithoutDash() {
        assertThat(agency("YA").announcementNumber(4556)).isEqualTo("YA4556");
        assertThat(agency("PÑ").announcementNumber(4553)).isEqualTo("PÑ4553");
    }

    @Test
    void withoutPointPrefixNothingIsNumbered() {
        assertThatThrownBy(() -> agency(null).remissionNumber(1))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("La agencia Yacuanquer no tiene prefijo del punto: el Administrador lo pone en Usuarios,"
                        + " sección Agencias.");
        assertThatThrownBy(() -> agency(" ").announcementNumber(1)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void theAnnouncementSequenceIsTheNumberWithoutThePrefix() {
        assertThat(Agency.announcementSequence("YA4556")).isEqualTo(4556);
        assertThat(Agency.announcementSequence("PÑ4553")).isEqualTo(4553);
        assertThat(Agency.announcementSequence("SDYA-4556")).isEqualTo(4556);
    }
}
