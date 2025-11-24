# 🔒 CONFIGURACIÓN DE SEGURIDAD - Variables de Entorno

## ⚠️ IMPORTANTE: Protección de Credenciales

Este proyecto utiliza variables de entorno para **proteger credenciales sensibles** y evitar que se suban a GitHub.

---

## 📋 Archivos de Configuración

| Archivo | ¿Se sube a GitHub? | Propósito |
|---------|-------------------|-----------|
| .env | ❌ **NO** | Contiene credenciales REALES (protegido por .gitignore) |
| .env.example | ✅ **SÍ** | Plantilla sin credenciales reales |
| docker-compose.yml | ✅ **SÍ** | Usa variables de entorno (sin credenciales hardcodeadas) |

---

## 🚀 Configuración Inicial (Para Nuevos Desarrolladores)

### Paso 1: Clonar el repositorio
\\\ash
git clone https://github.com/TU_USUARIO/TU_REPO.git
cd TU_REPO
\\\

### Paso 2: Crear archivo .env
\\\ash
# Copiar la plantilla
cp .env.example .env

# O en Windows PowerShell:
Copy-Item .env.example .env
\\\

### Paso 3: Configurar credenciales
Edita el archivo \.env\ y reemplaza los valores de ejemplo con tus credenciales reales:

\\\env
# === EMAIL / SMTP ===
MAIL_HOST=sandbox.smtp.mailtrap.io
MAIL_PORT=2525
MAIL_USERNAME=TU_USERNAME_REAL  # ← Cambia esto
MAIL_PASSWORD=TU_PASSWORD_REAL  # ← Cambia esto
\\\

### Paso 4: Levantar la aplicación
\\\ash
docker-compose up --build
\\\

---

## 🔐 Obtener Credenciales

### Mailtrap (Recomendado para desarrollo)
1. Crea cuenta en: https://mailtrap.io/
2. Ve a **Email Testing** → **My Inbox**
3. Selecciona **"Sandbox de correo electrónico"**
4. Copia las credenciales SMTP:
   - Host: \sandbox.smtp.mailtrap.io\
   - Port: \2525\
   - Username: \	u-codigo-alfanumerico\
   - Password: \	u-password\
5. Pégalas en tu archivo \.env\

### Gmail (Para producción)
1. Activa verificación en dos pasos: https://myaccount.google.com/security
2. Genera contraseña de aplicación
3. Configura en \.env\:
   \\\env
   MAIL_HOST=smtp.gmail.com
   MAIL_PORT=587
   MAIL_USERNAME=tu-email@gmail.com
   MAIL_PASSWORD=tu-app-password-de-16-digitos
   \\\

---

## ✅ Verificar que .env NO se suba a GitHub

### Antes de hacer commit:
\\\ash
# Verificar que .env esté en .gitignore
git status

# NO deberías ver .env en la lista de archivos a subir
# Si aparece, verifica tu .gitignore
\\\

### Si accidentalmente agregaste .env:
\\\ash
# Remover del staging
git rm --cached .env

# Verificar que esté en .gitignore
cat .gitignore | grep .env
\\\

---

## 🛡️ Buenas Prácticas de Seguridad

### ✅ HACER:
- ✅ Usar archivo \.env\ para credenciales locales
- ✅ Subir \.env.example\ como plantilla
- ✅ Agregar \.env\ al \.gitignore\
- ✅ Usar variables de entorno en \docker-compose.yml\
- ✅ Documentar qué credenciales se necesitan

### ❌ NO HACER:
- ❌ Hardcodear credenciales en \docker-compose.yml\
- ❌ Subir archivo \.env\ a GitHub
- ❌ Compartir credenciales por email/chat
- ❌ Usar las mismas credenciales en producción y desarrollo
- ❌ Commitear archivos con contraseñas

---

## 🔍 Troubleshooting

### Error: "variable not set"
\\\
ERROR: The Compose file is invalid because:
Service spring-api has neither an image nor a build context specified.
At least one must be provided.
\\\

**Solución:** Verifica que el archivo \.env\ exista y tenga todas las variables necesarias.

### Error: "Authentication failed"
**Solución:** Verifica que las credenciales en \.env\ sean correctas.

### .env aparece en git status
**Solución:** 
\\\ash
git rm --cached .env
git add .gitignore
git commit -m "Agregar .env a .gitignore"
\\\

---

## 📚 Recursos Adicionales

- [Documentación de Docker Compose - Variables de Entorno](https://docs.docker.com/compose/environment-variables/)
- [Mailtrap Documentation](https://mailtrap.io/docs/)
- [Gmail App Passwords](https://support.google.com/accounts/answer/185833)

---

**¡Importante!** Nunca compartas tu archivo \.env\ con nadie. Cada desarrollador debe tener su propio archivo con sus propias credenciales.
