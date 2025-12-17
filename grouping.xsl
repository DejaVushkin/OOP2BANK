<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="xml" indent="yes"/>
    
    <xsl:key name="depositsByType" match="Deposit" use="@type"/>

    <xsl:template match="/Bank">
        <Bank_Grouped_By_Type>
            <xsl:for-each select="Deposit[generate-id() = generate-id(key('depositsByType', @type)[1])]">
                <xsl:variable name="currentType" select="@type"/>
                
                <xsl:element name="{$currentType}">
                    <xsl:for-each select="key('depositsByType', $currentType)">
                        <Item>
                            <Depositor><xsl:value-of select="Depositor"/></Depositor>
                            <Amount><xsl:value-of select="Amount"/></Amount>
                        </Item>
                    </xsl:for-each>
                </xsl:element>
            </xsl:for-each>
        </Bank_Grouped_By_Type>
    </xsl:template>
</xsl:stylesheet>