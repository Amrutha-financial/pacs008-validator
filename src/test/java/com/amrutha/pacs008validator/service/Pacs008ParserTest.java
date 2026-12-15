package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Pacs008ParserTest {

    private final Pacs008Parser parser = new Pacs008Parser();

    @Test
    void parsesSamplePayment() throws Exception {
        String xml;
        try (InputStream in = getClass().getResourceAsStream("/samples/pacs008-valid.xml")) {
            xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        PaymentMessage p = parser.parse(xml);

        assertThat(p.msgId()).isEqualTo("MSG-20261215-0001");
        assertThat(p.amount()).isEqualByComparingTo(new BigDecimal("25000.00"));
        assertThat(p.currency()).isEqualTo("USD");
        assertThat(p.debtorBic()).isEqualTo("BANKJPJT");
    }

    @Test
    void rejectsXmlWithDoctypeToPreventXxe() {
        String malicious = """
                <?xml version="1.0"?>
                <!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///c:/windows/win.ini"> ]>
                <Document><GrpHdr><MsgId>&xxe;</MsgId></GrpHdr></Document>
                """;
        assertThatThrownBy(() -> parser.parse(malicious))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBrokenXml() {
        assertThatThrownBy(() -> parser.parse("<Document><broken>"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}