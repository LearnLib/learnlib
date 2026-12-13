<?xml version="1.0" encoding="UTF-8"?>
<!--
Copyright (C) 2013-2026 TU Dortmund University
This file is part of LearnLib <https://learnlib.de>.

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="xml" encoding="UTF-8" indent="yes" omit-xml-declaration="yes"/>

    <xsl:template match="/licenseSummary">
        <xsl:text disable-output-escaping="yes">&lt;!DOCTYPE html&gt;&#10;</xsl:text>
        <html lang="en">
            <head>
                <meta charset="UTF-8"/>
                <title>Third-Party Dependencies and Licenses</title>
                <style>
                    body { font-family: sans-serif; margin: 2rem; line-height: 1.5; }
                    li { margin-bottom: 0.5rem; }
                </style>
            </head>
            <body>
                <h1>Third-Party Dependencies and Licenses</h1>
                <ul>
                    <xsl:for-each select="dependencies/dependency">
                        <li>
                            <strong>
                                <xsl:choose>
                                    <xsl:when test="name != ''">
                                        <xsl:value-of select="name"/>
                                    </xsl:when>
                                    <xsl:otherwise>
                                        <xsl:value-of select="artifactId"/>
                                    </xsl:otherwise>
                                </xsl:choose>
                            </strong>
                            <xsl:text> (</xsl:text>
                            <xsl:value-of select="concat(groupId, ':', artifactId, ':', version)"/>
                            <xsl:text>) </xsl:text>

                            <xsl:for-each select="licenses/license">
                                <xsl:if test="position() = 1">- </xsl:if>
                                <xsl:choose>
                                    <xsl:when test="url != ''">
                                        <a href="{url}">
                                            <xsl:value-of select="name"/>
                                        </a>
                                    </xsl:when>
                                    <xsl:otherwise>
                                        <xsl:value-of select="name"/>
                                    </xsl:otherwise>
                                </xsl:choose>
                                <xsl:if test="position() != last()">, </xsl:if>
                            </xsl:for-each>
                        </li>
                    </xsl:for-each>
                </ul>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
