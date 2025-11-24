# 📤 GUÍA PARA SUBIR A GITHUB

## ✅ Checklist de Seguridad (ANTES de hacer commit)

- [x] Archivo \.env\ creado con credenciales reales
- [x] Archivo \.env\ agregado a \.gitignore\
- [x] Archivo \.env.example\ creado (SIN credenciales reales)
- [x] \docker-compose.yml\ usa variables de entorno
- [x] Credenciales eliminadas de \docker-compose.yml\

---

## 🚀 Pasos para Subir a GitHub

### 1. Verificar estado de Git
\\\ash
git status
\\\

**Deberías ver:**
- ✅ \.env.example\ (nuevo archivo)
- ✅ \.gitignore\ (modificado)
- ✅ \docker-compose.yml\ (modificado)
- ✅ Archivos de código modificados
- ❌ \.env\ NO debe aparecer (está protegido)

---

### 2. Verificar que .env NO esté en staging
\\\ash
# Si .env aparece en git status, removelo:
git rm --cached .env

# Verificar .gitignore
cat .gitignore | grep .env
\\\

---

### 3. Agregar archivos al staging
\\\ash
# Agregar todos los archivos (excepto .env que está en .gitignore)
git add .

# O agregar archivos específicos:
git add .gitignore
git add .env.example
git add docker-compose.yml
git add src/
git add pom.xml
git add CONFIGURACION-SEGURIDAD.md
git add EMAIL-SETUP.md
git add RESUMEN-IMPLEMENTACION-EMAIL.md
\\\

---

### 4. Hacer commit
\\\ash
git commit -m "feat: Implementar envío de emails con seguridad

- Agregar EmailService para envío de correos
- Implementar emails de bienvenida y notificación de login
- Configurar Mailtrap para testing
- Agregar procesamiento asíncrono (@Async)
- Proteger credenciales con archivo .env
- Actualizar .gitignore para seguridad
- Crear .env.example como plantilla
- Documentar configuración de seguridad

BREAKING CHANGE: Ahora se requiere archivo .env para configuración"
\\\

---

### 5. Subir a GitHub
\\\ash
# Si es la primera vez:
git remote add origin https://github.com/TU_USUARIO/TU_REPO.git
git branch -M main
git push -u origin main

# Si ya existe el repositorio:
git push
\\\

---

## 🔍 Verificación Post-Push

### 1. Ve a tu repositorio en GitHub

### 2. Verifica que estos archivos EXISTAN:
- ✅ \.env.example\
- ✅ \.gitignore\
- ✅ \docker-compose.yml\ (con variables de entorno)
- ✅ \CONFIGURACION-SEGURIDAD.md\

### 3. Verifica que este archivo NO EXISTA:
- ❌ \.env\ (debe estar protegido)

### 4. Abre \docker-compose.yml\ en GitHub
Deberías ver:
\\\yaml
MAIL_USERNAME: \
MAIL_PASSWORD: \
\\\

**NO deberías ver:**
\\\yaml
MAIL_USERNAME: 5c286174d3039d  # ❌ Esto es malo
MAIL_PASSWORD: 9bc944ae8c4c8c  # ❌ Esto es malo
\\\

---

## 🛡️ Si Accidentalmente Subiste Credenciales

### Opción 1: Commit nuevo (si fue reciente)
\\\ash
# Editar archivos para remover credenciales
# Luego:
git add .
git commit -m "security: Remover credenciales hardcodeadas"
git push
\\\

### Opción 2: Reescribir historial (si las credenciales están en commits antiguos)
\\\ash
# ⚠️ CUIDADO: Esto reescribe el historial
git filter-branch --force --index-filter \
  "git rm --cached --ignore-unmatch .env" \
  --prune-empty --tag-name-filter cat -- --all

git push origin --force --all
\\\

### Opción 3: Usar BFG Repo-Cleaner (recomendado)
\\\ash
# Descargar BFG: https://rtyley.github.io/bfg-repo-cleaner/
java -jar bfg.jar --delete-files .env
git reflog expire --expire=now --all
git gc --prune=now --aggressive
git push --force
\\\

**IMPORTANTE:** Después de limpiar el historial, **cambia todas las credenciales** que fueron expuestas.

---

## 📋 Comandos Rápidos

\\\ash
# Ver qué archivos se subirán
git status

# Ver diferencias
git diff

# Ver archivos ignorados
git status --ignored

# Verificar que .env esté ignorado
git check-ignore -v .env

# Debería mostrar: .gitignore:XX:.env    .env
\\\

---

## 🎯 Resumen

| Archivo | GitHub | Local |
|---------|--------|-------|
| \.env\ | ❌ NO | ✅ SÍ |
| \.env.example\ | ✅ SÍ | ✅ SÍ |
| \.gitignore\ | ✅ SÍ | ✅ SÍ |
| \docker-compose.yml\ | ✅ SÍ (sin credenciales) | ✅ SÍ |

---

**¡Listo para subir a GitHub de forma segura!** 🚀
