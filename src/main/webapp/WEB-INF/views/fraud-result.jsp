<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Banco Kokunas - Fraud Guard - Resultado</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="navbar">
    <span class="logo">&#128737;</span>
    <span class="brand-name">Banco Kokunas</span>
    <span class="subtitle">Fraud Guard - motor de riesgo</span>
</div>
<div class="container">
    <h1>Resultado de la comprobación</h1>
    <div class="card result-box">
        <p><strong>NIF:</strong> <s:property value="customerNif"/></p>
        <p><strong>Tipo de operación:</strong> <s:property value="transactionType"/></p>
        <p><strong>Importe:</strong> <s:property value="amount"/> EUR</p>
        <p><strong>Puntuación de riesgo:</strong> <s:property value="fraudScore"/>/100</p>
        <p><strong>Nivel de riesgo:</strong>
            <s:if test="riskLevel == 'LOW'"><span class="badge badge-low">BAJO</span></s:if>
            <s:elseif test="riskLevel == 'MEDIUM'"><span class="badge badge-medium">MEDIO</span></s:elseif>
            <s:else><span class="badge badge-high">ALTO</span></s:else>
        </p>
        <p><strong>Decisión:</strong>
            <s:if test="approved">✅ Aprobado</s:if>
            <s:else>⛔ Rechazado - requiere revisión manual</s:else>
        </p>
    </div>
    <a class="btn" href="fraudCheckForm">Nueva comprobación</a>
</div>
</body>
</html>
