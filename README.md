# TP 10 : Client REST Android Retrofit

> **Auteur** : Ilyas MICHICH  
> **Date** : Janvier 2026  
> **Technologies** : Android, Kotlin, Retrofit, XML/JSON

## 📖 Description

Application **Android** utilisant **Retrofit** pour consommer des APIs REST. Supporte les formats de données **JSON** et **XML**.

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                Android Application                           │
│              (Activities, ViewModels)                        │
└─────────────────────┬───────────────────────────────────────┘
                      │ Retrofit
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                   API Interface                              │
│        (Annotations @GET, @POST, @PUT, @DELETE)             │
└─────────────────────┬───────────────────────────────────────┘
                      │
       ┌──────────────┴──────────────┐
       ▼                             ▼
┌─────────────┐            ┌─────────────┐
│    JSON     │            │     XML     │
│  (Gson)     │            │  (Simple)   │
└─────────────┘            └─────────────┘
```

## 🚀 Exécution

Ouvrir le projet dans Android Studio et exécuter sur émulateur ou appareil.

---

**TP 10** - Client REST Android Retrofit  
*Projet réalisé par Ilyas MICHICH - Janvier 2026*
