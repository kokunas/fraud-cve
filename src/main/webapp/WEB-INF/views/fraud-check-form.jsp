<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Banco Kokunas - Fraud Guard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="navbar">
    <span class="logo">&#128737;</span>
    <span class="brand-name">Banco Kokunas</span>
    <span class="subtitle">Fraud Guard - motor de riesgo</span>
</div>
<div class="container">
    <h1>Comprobación de riesgo</h1>
    <p class="muted">Servicio interno invocado por bankdemo antes de aprobar una hipoteca o transferencia.</p>
    <div class="card">
        <form class="form-card" action="fraudCheck" method="post">
            <div>
                <label for="customerNif">NIF del cliente</label><br/>
                <input type="text" id="customerNif" name="customerNif" placeholder="12345678A" required/>
            </div>
            <div>
                <label for="transactionType">Tipo de operación</label><br/>
                <select id="transactionType" name="transactionType">
                    <option value="TRANSFER">Transferencia</option>
                    <option value="MORTGAGE">Hipoteca</option>
                </select>
            </div>
            <div>
                <label for="amount">Importe (EUR)</label><br/>
                <input type="number" id="amount" name="amount" step="0.01" min="0" placeholder="5000.00" required/>
            </div>
            <button type="submit">Calcular riesgo</button>
        </form>
    </div>
</div>
</body>
</html>
