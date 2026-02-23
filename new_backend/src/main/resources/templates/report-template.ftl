<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
    <w:body>
        <w:p>
            <w:pPr>
                <w:jc w:val="center"/>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="32"/>
                </w:rPr>
            </w:pPr>
            <w:r>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="32"/>
                </w:rPr>
                <w:t>${reportType!"学生技能分析报告"}</w:t>
            </w:r>
        </w:p>

        <w:p>
            <w:pPr>
                <w:spacing w:before="200" w:after="200"/>
            </w:pPr>
        </w:p>

        <!-- 学生基本信息 -->
        <w:p>
            <w:r>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="24"/>
                </w:rPr>
                <w:t>一、学生基本信息</w:t>
            </w:r>
        </w:p>

        <w:tbl>
            <w:tblPr>
                <w:tblW w:w="0" w:type="auto"/>
                <w:tblBorders>
                    <w:top w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                    <w:left w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                    <w:bottom w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                    <w:right w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                </w:tblBorders>
            </w:tblPr>
            <w:tblGrid>
                <w:gridCol w:w="2000"/>
                <w:gridCol w:w="3000"/>
            </w:tblGrid>
            <w:tr>
                <w:tc>
                    <w:p>
                        <w:r>
                            <w:t>学生姓名</w:t>
                        </w:r>
                    </w:p>
                </w:tc>
                <w:tc>
                    <w:p>
                        <w:r>
                            <w:t>${studentName!"-"}</w:t>
                        </w:r>
                    </w:p>
                </w:tc>
            </w:tr>
            <w:tr>
                <w:tc>
                    <w:p>
                        <w:r>
                            <w:t>学历层次</w:t>
                        </w:r>
                    </w:p>
                </w:tc>
                <w:tc>
                    <w:p>
                        <w:r>
                            <w:t>${educationLevel!"-"}</w:t>
                        </w:r>
                    </w:p>
                </w:tc>
            </w:tr>
        </w:tbl>

        <!-- 技能信息 -->
        <w:p>
            <w:r>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="24"/>
                </w:rPr>
                <w:t>二、技能掌握情况</w:t>
            </w:r>
        </w:p>

        <#if skills?? && skills?size gt 0>
            <w:tbl>
                <w:tblPr>
                    <w:tblW w:w="0" w:type="auto"/>
                    <w:tblBorders>
                        <w:top w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                        <w:left w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                        <w:bottom w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                        <w:right w:val="single" w:sz="4" w:space="0" w:color="auto"/>
                    </w:tblBorders>
                </w:tblPr>
                <w:tblGrid>
                    <w:gridCol w:w="2000"/>
                    <w:gridCol w:w="1500"/>
                    <w:gridCol w:w="2500"/>
                </w:tblGrid>
                <w:tr>
                    <w:tc>
                        <w:p>
                            <w:r>
                                <w:t>技能名称</w:t>
                            </w:r>
                        </w:p>
                    </w:tc>
                    <w:tc>
                        <w:p>
                            <w:r>
                                <w:t>掌握程度</w:t>
                            </w:r>
                        </w:p>
                    </w:tc>
                    <w:tc>
                        <w:p>
                            <w:r>
                                <w:t>描述</w:t>
                            </w:r>
                        </w:p>
                    </w:tc>
                </w:tr>
                <#list skills as skill>
                    <w:tr>
                        <w:tc>
                            <w:p>
                                <w:r>
                                    <w:t>${skill.name!"-"}</w:t>
                                </w:r>
                            </w:p>
                        </w:tc>
                        <w:tc>
                            <w:p>
                                <w:r>
                                    <w:t>${skill.level!"-"}</w:t>
                                </w:r>
                            </w:p>
                        </w:tc>
                        <w:tc>
                            <w:p>
                                <w:r>
                                    <w:t>${skill.description!"-"}</w:t>
                                </w:r>
                            </w:p>
                        </w:tc>
                    </w:tr>
                </#list>
            </w:tbl>
        <#else>
            <w:p>
                <w:r>
                    <w:t>暂无技能信息</w:t>
                </w:r>
            </w:p>
        </#if>

        <!-- 证书信息 -->
        <w:p>
            <w:r>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="24"/>
                </w:rPr>
                <w:t>三、证书获得情况</w:t>
            </w:r>
        </w:p>

        <#if certificates?? && certificates?size gt 0>
            <w:p>
                <#list certificates as certificate>
                    <w:r>
                        <w:t>${certificate_index + 1}. ${certificate}</w:t>
                    </w:r>
                    <w:br/>
                </#list>
            </w:p>
        <#else>
            <w:p>
                <w:r>
                    <w:t>暂无证书信息</w:t>
                </w:r>
            </w:p>
        </#if>

        <!-- 分析总结 -->
        <w:p>
            <w:r>
                <w:rPr>
                    <w:b/>
                    <w:sz w:val="24"/>
                </w:rPr>
                <w:t>四、分析总结</w:t>
            </w:r>
        </w:p>

        <w:p>
            <w:r>
                <w:t>${summary!"暂无总结信息"}</w:t>
            </w:r>
        </w:p>

        <!-- 生成日期 -->
        <w:p>
            <w:pPr>
                <w:jc w:val="right"/>
            </w:pPr>
            <w:r>
                <w:t>生成日期：${generateDate!"-"}</w:t>
            </w:r>
        </w:p>

        <w:sectPr>
            <w:pgSz w:w="11906" w:h="16838"/>
            <w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440" w:header="851" w:footer="992" w:gutter="0"/>
            <w:cols w:space="425"/>
            <w:docGrid w:type="lines" w:linePitch="312"/>
        </w:sectPr>
    </w:body>
</w:document>