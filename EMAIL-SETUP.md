# 📧 Configuración de Envío de Emails

## ✅ ¿Qué se implementó?

Se agregó funcionalidad de envío de correos electrónicos automáticos cuando:
1. **Un usuario se registra** → Recibe email de bienvenida
2. **Un usuario hace login** → Recibe notificación de inicio de sesión

## 🔧 Configuración Requerida

### Opción 1: Gmail (Recomendado para pruebas)

#### Paso 1: Habilitar verificación en dos pasos
1. Ve a tu cuenta de Google: https://myaccount.google.com/
2. Click en **Seguridad** (menú izquierdo)
3. Busca **Verificación en dos pasos** y actívala

#### Paso 2: Generar contraseña de aplicación
1. En la misma sección de Seguridad
2. Busca **Contraseñas de aplicaciones**
3. Selecciona:
   - App: **Correo**
   - Dispositivo: **Otro (nombre personalizado)** → Escribe "Spring Boot App"
4. Click en **Generar**
5. **Copia la contraseña de 16 dígitos** (sin espacios)

#### Paso 3: Configurar en tu proyecto

**Si corres la app SIN Docker (local):**

Edita `src/main/resources/application.properties`:
```properties
spring.mail.username=tu-email@gmail.com
spring.mail.password=abcd efgh ijkl mnop  # La contraseña de 16 dígitos
```

**Si corres la app CON Docker:**

Edita `docker-compose.yml`:
```yaml
environment:
  MAIL_USERNAME: tu-email@gmail.com
  MAIL_PASSWORD: abcdefghijklmnop  # Sin espacios
```

---

### Opción 2: Mailtrap (Recomendado para desarrollo)

Mailtrap es un servicio que "atrapa" los emails sin enviarlos realmente. Perfecto para testing.

1. Crea una cuenta gratis en: https://mailtrap.io/
2. Ve a **Email Testing** → **Inboxes** → **My Inbox**
3. Copia las credenciales SMTP

**Configuración:**
```properties
spring.mail.host=sandbox.smtp.mailtrap.io
spring.mail.port=2525
spring.mail.username=tu-username-de-mailtrap
spring.mail.password=tu-password-de-mailtrap
```

---

### Opción 3: Outlook/Hotmail

```properties
spring.mail.host=smtp-mail.outlook.com
spring.mail.port=587
spring.mail.username=tu-email@outlook.com
spring.mail.password=tu-contraseña
```

---

## 🚀 Cómo Probar

### 1. Registrar un usuario

**Request:**
```bash
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "username": "test@example.com",
  "password": "123456",
  "firstname": "Juan",
  "lastname": "Pérez",
  "country": "Colombia"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Email enviado:**
```
Para: test@example.com
Asunto: ¡Bienvenido a nuestra plataforma! 🎉

Hola Juan,

¡Tu registro ha sido exitoso! 🎊

Gracias por unirte a nuestra plataforma...
```

---

### 2. Hacer Login

**Request:**
```bash
POST http://localhost:8080/login
Content-Type: application/json

{
  "username": "test@example.com",
  "password": "123456"
}
```

**Email enviado:**
```
Para: test@example.com
Asunto: Nuevo inicio de sesión detectado 🔐

Hola Juan,

Se ha detectado un nuevo inicio de sesión en tu cuenta...
```

---

## 📝 Archivos Modificados

1. ✅ `pom.xml` - Agregada dependencia `spring-boot-starter-mail`
2. ✅ `DemoJwtApplication.java` - Agregado `@EnableAsync`
3. ✅ `EmailService.java` - **NUEVO** servicio para enviar emails
4. ✅ `AuthService.java` - Integración con EmailService
5. ✅ `application.properties` - Configuración SMTP
6. ✅ `docker-compose.yml` - Variables de entorno para email

---

## 🔍 Cómo Funciona (Explicación Técnica)

### Flujo de Registro:
```
1. Usuario envía POST /api/users
   ↓
2. AuthService.register() crea el usuario
   ↓
3. Se guarda en la base de datos
   ↓
4. Se genera el token JWT
   ↓
5. emailService.sendWelcomeEmail() se ejecuta en SEGUNDO PLANO (@Async)
   ↓
6. Se retorna el token al usuario INMEDIATAMENTE
   ↓
7. El email se envía en paralelo (no bloquea la respuesta)
```

### ¿Por qué @Async?
```java
@Async
public void sendWelcomeEmail(String toEmail, String username) {
    // Este método se ejecuta en un hilo separado
    // No afecta el tiempo de respuesta del registro
}
```

**Sin @Async:**
- Tiempo de respuesta: ~2-3 segundos (espera envío de email)

**Con @Async:**
- Tiempo de respuesta: ~200-300ms (retorna token inmediatamente)
- Email se envía en segundo plano

---

## ⚠️ Troubleshooting

### Error: "Authentication failed"
- ✅ Verifica que estés usando la **contraseña de aplicación** (no tu contraseña normal)
- ✅ Verifica que la verificación en dos pasos esté activada

### Error: "Could not connect to SMTP host"
- ✅ Verifica que el puerto sea 587 (no 465)
- ✅ Verifica que `starttls.enable=true`

### Los emails no llegan
- ✅ Revisa la carpeta de SPAM
- ✅ Verifica los logs de la aplicación: `[Rabbit] Mensaje recibido: ...`
- ✅ Usa Mailtrap para testing (atrapa todos los emails)

### Error: "Mail server connection failed"
- ✅ Verifica tu conexión a internet
- ✅ Algunos firewalls bloquean el puerto 587

---

## 🎯 Próximos Pasos (Opcional)

1. **Templates HTML**: Usar Thymeleaf para emails con diseño
2. **Verificación de email**: Enviar link de confirmación antes de activar cuenta
3. **Recuperación de contraseña**: Ya implementado, pero se puede mejorar
4. **Emails transaccionales**: Notificaciones de cambios en la cuenta

---

## 📚 Recursos Adicionales

- [Spring Mail Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/integration.html#mail)
- [Gmail App Passwords](https://support.google.com/accounts/answer/185833)
- [Mailtrap](https://mailtrap.io/)
- [SendGrid](https://sendgrid.com/)

---

**¡Listo! Ahora tu aplicación envía emails automáticamente.** 🎉
