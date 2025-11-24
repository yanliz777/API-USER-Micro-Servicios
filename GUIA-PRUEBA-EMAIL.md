# 📧 GUÍA PASO A PASO - PRUEBA DE ENVÍO DE EMAILS

## ✅ PASO 1: Verificar que la aplicación esté corriendo

```bash
# Verificar contenedores
docker ps

# Deberías ver:
# - mysql-container
# - rabbitmq
# - spring-api-container
# - loki
# - grafana
# - promtail
```

---

## ✅ PASO 2: Verificar logs de la aplicación

```bash
# Ver logs en tiempo real
docker logs spring-api-container -f

# Busca esta línea:
# "Started DemoJwtApplication in X seconds"
```

---

## ✅ PASO 3: Registrar un usuario (Opción A - PowerShell)

```powershell
# Copia y pega este comando en PowerShell:

$body = @{
    username = "test@example.com"
    password = "123456"
    firstname = "Juan"
    lastname = "Pérez"
    country = "Colombia"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method POST -Body $body -ContentType "application/json"

# Ver respuesta:
$response | ConvertTo-Json
```

**Respuesta esperada:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNzMyNDEwMDAwLCJleHAiOjE3MzI0OTY0MDB9.xyz123..."
}
```

---

## ✅ PASO 3: Registrar un usuario (Opción B - cURL)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"test@example.com\",\"password\":\"123456\",\"firstname\":\"Juan\",\"lastname\":\"Pérez\",\"country\":\"Colombia\"}"
```

---

## ✅ PASO 3: Registrar un usuario (Opción C - Postman/Insomnia)

**URL:** `POST http://localhost:8080/api/users`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "username": "test@example.com",
  "password": "123456",
  "firstname": "Juan",
  "lastname": "Pérez",
  "country": "Colombia"
}
```

---

## ✅ PASO 4: Verificar logs de envío de email

```bash
docker logs spring-api-container --tail 50
```

**Busca estas líneas:**
```
📧 Preparando email de bienvenida para: test@example.com
✅ Email de bienvenida enviado exitosamente a: test@example.com
```

---

## ✅ PASO 5: Verificar email en Mailtrap

1. Ve a https://mailtrap.io/
2. Login con tu cuenta
3. Ve a **"Email Testing"** → **"My Inbox"**
4. Deberías ver un nuevo email:

```
From: 5c286174d3039d@inbox.mailtrap.io
To: test@example.com
Subject: ¡Bienvenido a nuestra plataforma! 🎉

Hola Juan,

¡Tu registro ha sido exitoso! 🎊

Gracias por unirte a nuestra plataforma. Tu cuenta ha sido creada correctamente.

Detalles de tu cuenta:
- Usuario: test@example.com
- Email: test@example.com

Ya puedes iniciar sesión y comenzar a usar todos nuestros servicios.

Si tienes alguna pregunta, no dudes en contactarnos.

¡Bienvenido a bordo!

Saludos,
El equipo de desarrollo
```

---

## ✅ PASO 6: Probar Login (envía otro email)

```powershell
$loginBody = @{
    username = "test@example.com"
    password = "123456"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method POST -Body $loginBody -ContentType "application/json"

$loginResponse | ConvertTo-Json
```

**Verifica en Mailtrap:**
```
Subject: Nuevo inicio de sesión detectado 🔐

Hola Juan,

Se ha detectado un nuevo inicio de sesión en tu cuenta.

Si fuiste tú, puedes ignorar este mensaje.
Si NO reconoces este inicio de sesión, te recomendamos cambiar tu contraseña inmediatamente.

Saludos,
El equipo de seguridad
```

---

## 🔍 TROUBLESHOOTING

### ❌ Error: "Connection refused"
```bash
# Verifica que el contenedor esté corriendo
docker ps | findstr spring-api

# Verifica los logs
docker logs spring-api-container
```

### ❌ Error 500: "Internal Server Error"
```bash
# Ver logs de error
docker logs spring-api-container 2>&1 | findstr /i "error exception"

# Posibles causas:
# 1. EmailService no se inyectó correctamente
# 2. Credenciales de Mailtrap incorrectas
# 3. Puerto 2525 bloqueado por firewall
```

### ❌ No llega el email a Mailtrap
```bash
# Verifica las credenciales en docker-compose.yml
# Líneas 80-83:
MAIL_HOST: sandbox.smtp.mailtrap.io
MAIL_PORT: 2525
MAIL_USERNAME: 5c286174d3039d  # ← Verifica que sea correcto
MAIL_PASSWORD: 9bc944ae8c4c8c  # ← Verifica que sea correcto

# Reconstruye el contenedor
docker-compose down
docker-compose up --build -d
```

### ❌ Email se envía pero con error en logs
```
❌ Error al enviar email de bienvenida a test@example.com: Authentication failed
```

**Solución:**
- Verifica username y password en Mailtrap
- Asegúrate de copiar las credenciales correctas
- Verifica que no haya espacios extra

---

## 📊 VERIFICACIÓN COMPLETA

### Checklist:
- [ ] Contenedores corriendo (`docker ps`)
- [ ] Aplicación iniciada (logs: "Started DemoJwtApplication")
- [ ] Usuario registrado (respuesta con token)
- [ ] Logs muestran: "📧 Preparando email de bienvenida"
- [ ] Logs muestran: "✅ Email enviado exitosamente"
- [ ] Email visible en Mailtrap inbox
- [ ] Login funciona (respuesta con token)
- [ ] Email de login visible en Mailtrap

---

## 🎯 COMANDOS RÁPIDOS

```bash
# Ver todos los logs
docker-compose logs -f

# Ver solo logs de Spring
docker logs spring-api-container -f

# Reiniciar solo Spring (sin reconstruir)
docker-compose restart spring-api

# Reconstruir todo
docker-compose down
docker-compose up --build -d

# Ver estado de contenedores
docker-compose ps
```

---

## 📧 EMAILS QUE DEBERÍAS VER EN MAILTRAP

### 1. Email de Registro:
- **Subject:** ¡Bienvenido a nuestra plataforma! 🎉
- **To:** test@example.com
- **Content:** Mensaje de bienvenida con detalles de la cuenta

### 2. Email de Login:
- **Subject:** Nuevo inicio de sesión detectado 🔐
- **To:** test@example.com
- **Content:** Notificación de seguridad

---

**¡Listo para probar!** 🚀
