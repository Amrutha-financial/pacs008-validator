package com.amrutha.pacs008validator.service;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.xml.XMLConstants;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;

@Service
public class Pacs008Transformer {

    private final Templates templates;

    public Pacs008Transformer() {
        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            // Security: block external DTDs and stylesheets
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
            templates = factory.newTemplates(new StreamSource(
                    new ClassPathResource("xslt/pacs008-to-internal.xsl").getInputStream()));
        } catch (Exception e) {
            throw new IllegalStateException("Could not load XSLT stylesheet", e);
        }
    }

    public String transform(String xml) {
        try {
            StringWriter out = new StringWriter();
            templates.newTransformer()
                    .transform(new StreamSource(new StringReader(xml)), new StreamResult(out));
            return out.toString();
        } catch (TransformerException e) {
            throw new IllegalArgumentException("Transformation failed: " + e.getMessage(), e);
        }
    }
}