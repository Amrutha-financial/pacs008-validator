<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08"
                exclude-result-prefixes="p">

    <xsl:output method="xml" indent="yes"/>

    <xsl:template match="/">
        <xsl:variable name="tx" select="/p:Document/p:FIToFICstmrCdtTrf/p:CdtTrfTxInf"/>
        <InternalPayment>
            <MessageId><xsl:value-of select="/p:Document/p:FIToFICstmrCdtTrf/p:GrpHdr/p:MsgId"/></MessageId>
            <Uetr><xsl:value-of select="$tx/p:PmtId/p:UETR"/></Uetr>
            <Amount currency="{$tx/p:IntrBkSttlmAmt/@Ccy}"><xsl:value-of select="$tx/p:IntrBkSttlmAmt"/></Amount>
            <ValueDate><xsl:value-of select="$tx/p:IntrBkSttlmDt"/></ValueDate>
            <Payer name="{$tx/p:Dbtr/p:Nm}" bank="{$tx/p:DbtrAgt/p:FinInstnId/p:BICFI}"/>
            <Payee name="{$tx/p:Cdtr/p:Nm}" bank="{$tx/p:CdtrAgt/p:FinInstnId/p:BICFI}"/>
        </InternalPayment>
    </xsl:template>
</xsl:stylesheet>