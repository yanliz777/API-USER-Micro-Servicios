# ========================================
# SCRIPT DE PRUEBA - REGISTRO DE USUARIO
# ========================================

Write-Host "`n=== PRUEBA DE ENVÍO DE EMAIL ===" -ForegroundColor Cyan
Write-Host "Registrando usuario test@example.com...`n" -ForegroundColor Yellow

# Datos del usuario a registrar
$body = @{
    username = "test@example.com"
    password = "123456"
    firstname = "Juan"
    lastname = "Pérez"
    country = "Colombia"
} | ConvertTo-Json

Write-Host "Enviando petición POST a http://localhost:8080/api/users..." -ForegroundColor Gray

try {
    # Registrar usuario
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/users" `
                                  -Method POST `
                                  -Body $body `
                                  -ContentType "application/json"
    
    Write-Host "`n✅ REGISTRO EXITOSO!" -ForegroundColor Green
    Write-Host "`nToken JWT recibido:" -ForegroundColor Cyan
    Write-Host $response.token -ForegroundColor White
    
    Write-Host "`n📧 Ahora verifica:" -ForegroundColor Yellow
    Write-Host "1. Los logs de Docker: docker logs spring-api-container --tail 50" -ForegroundColor Gray
    Write-Host "2. Tu inbox en Mailtrap: https://mailtrap.io/" -ForegroundColor Gray
    Write-Host "3. Deberías ver un email de bienvenida`n" -ForegroundColor Gray
    
} catch {
    Write-Host "`n❌ ERROR AL REGISTRAR USUARIO" -ForegroundColor Red
    Write-Host "Detalles del error:" -ForegroundColor Yellow
    Write-Host $_.Exception.Message -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        $reader.DiscardBufferedData()
        $responseBody = $reader.ReadToEnd()
        Write-Host "`nRespuesta del servidor:" -ForegroundColor Yellow
        Write-Host $responseBody -ForegroundColor Red
    }
    
    Write-Host "`n🔍 Verifica los logs:" -ForegroundColor Yellow
    Write-Host "docker logs spring-api-container --tail 100`n" -ForegroundColor Gray
}

Write-Host "`n=== FIN DE LA PRUEBA ===" -ForegroundColor Cyan
