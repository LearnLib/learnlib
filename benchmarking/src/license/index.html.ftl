<!DOCTYPE html>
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
    <#if dependencyMap?size == 0>
        <p>This project has no third-party dependencies.</p>
    <#else>
        <ul>
        <#list dependencyMap as entry>
            <#assign p = entry.getKey()/>
            <#assign resolvedLicenses = entry.getValue()/>
            <li>
                <strong>${(p.name!p.artifactId)?html}</strong>
                (<code>${p.groupId}:${p.artifactId}:${p.version}</code>)
                -
                <#if p.licenses?has_content>
                    <#list p.licenses as lic>
                        <#if lic.url?has_content>
                            <a href="${lic.url?html}">${(lic.name!"License")?html}</a><#sep>, </#sep>
                        <#else>
                            ${(lic.name!"Unknown License")?html}<#sep>, </#sep>
                        </#if>
                    </#list>
                <#else>
                    <#list resolvedLicenses as licName>${licName?html}<#sep>, </#sep></#list>
                </#if>
            </li>
        </#list>
        </ul>
    </#if>
</body>
</html>
