package com.amrutha.pacs008validator.service;

import com.amrutha.pacs008validator.model.PaymentMessage;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Service
public class Pacs008Parser {

    public PaymentMessage parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Security: block DOCTYPE declarations to prevent XXE attacks
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setNamespaceAware(false);

            Document doc = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            XPath xp = XPathFactory.newInstance().newXPath();

            String amountText = xp.evaluate("//CdtTrfTxInf/IntrBkSttlmAmt", doc).trim();

            return new PaymentMessage(
                    xp.evaluate("//GrpHdr/MsgId", doc).trim(),
                    xp.evaluate("//PmtId/UETR", doc).trim(),
                    amountText.isEmpty() ? null : new BigDecimal(amountText),
                    xp.evaluate("//CdtTrfTxInf/IntrBkSttlmAmt/@Ccy", doc).trim(),
                    xp.evaluate("//Dbtr/Nm", doc).trim(),
                    xp.evaluate("//Cdtr/Nm", doc).trim(),
                    xp.evaluate("//DbtrAgt/FinInstnId/BICFI", doc).trim(),
                    xp.evaluate("//CdtrAgt/FinInstnId/BICFI", doc).trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid pacs.008 XML: " + e.getMessage(), e);
        }
    }
}