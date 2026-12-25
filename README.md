# 🌱 ReVive – Give Things a Second Life!

### Have It? Share It. Need It? Take It.

**Right Thing. Right Person. Right Time.**

ReVive is a community-driven donation and reuse platform that helps people share unused items and discover things they need.

We all have items at home that we no longer use, but those same items might be useful to someone else. ReVive aims to bridge this gap by encouraging donation, sharing, reuse, and sustainability.

🌐 **Live Website:** https://revivve.netlify.app/

---

## 💡 About the Project

ReVive is built around a simple idea:

> What is unused for someone can be useful for someone else.

It is not intended to be a traditional buying and selling marketplace like OLX or Facebook Marketplace. Its primary focus is helping people share useful resources, discover available items, and connect with people who need them.

The goal is to reduce unnecessary waste and encourage a helpful, resource-conscious community.

## ✨ Features

### 1. Share an Item
Users can list unused or extra items that may be useful to someone else.

### 2. Discover Items
Explore items shared by other users across different categories.

### 3. Request an Item
Users can post requests for items they need.

### 4. Location Feature
Add an item's approximate location so interested users can understand where it is available.

### 5. AI Reuse Assistant
An AI-powered assistant that accepts an item description or image and suggests:
- Creative ways to reuse an item.
- Possible repair ideas.
- Alternative uses for existing items.

### 6. User Authentication
Register and log in to access platform features.

### 7. Contact Feature
Connect with other users through the contact details available on listings.

### 8. Manage Your Listings
Users can manage and permanently delete their own listings.

### 9. Progressive Web App (PWA)
ReVive can be installed on supported devices through the browser without downloading it from the Play Store.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java, Spring Boot |
| API | REST APIs |
| Database | TiDB Cloud (MySQL-compatible) |
| ORM | Spring Data JPA / Hibernate |
| Authentication | Spring Security, JWT |
| Database Migration | Flyway |
| Image Storage | Cloudinary |
| AI Assistant | AI API integration |
| Frontend Hosting | Netlify |
| Backend Hosting | Render |

---

## 🏗️ System Architecture

ReVive follows a separate frontend and backend architecture.

```text
             USER
               |
               v
       REVIVE FRONTEND
            Netlify
               |
               | HTTPS / REST API
               v
       SPRING BOOT BACKEND
             Render
               |
       +-------+-------+
       |       |       |
       v       v       v
     TiDB  Cloudinary  AI API
   Database   Images   Assistant
```

### Deployment

- **Frontend:** Netlify
- **Backend:** Render
- **Database:** TiDB Cloud
- **Image Storage:** Cloudinary

Live URL: https://revivve.netlify.app/

---

## 📱 Install ReVive

ReVive is available as a Progressive Web App (PWA).

To install it on your phone:

1. Open https://revivve.netlify.app/ in Chrome.
2. Tap the three-dot menu in the browser.
3. Select **Install App** or **Add to Home Screen**.
4. Tap Install / Add.

ReVive will appear on your Home Screen and can be accessed like an app.

---

## 🎯 Project Objectives

- Encourage donation and sharing of unused items.
- Connect people who have useful items with people who need them.
- Promote reuse instead of unnecessary disposal.
- Reduce waste and encourage sustainability.
- Use AI to suggest creative reuse and repair ideas.
- Build a community around resource sharing and helping others.

---

## ⚙️ Local Development Setup

### Prerequisites

- Java 17
- Maven
- IntelliJ IDEA or another Java IDE
- MySQL-compatible database
- Cloudinary account for image storage

### 1. Clone the Repository

```bash
git clone https://github.com/shivansh1512x/ReVive.git
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA as a Maven project.

### 3. Configure Environment Variables

Configure the required application properties through environment variables:

| Variable | Purpose |
|---|---|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Cloudinary API secret |

Also configure any AI provider credentials required by the application.

Never commit passwords, API keys, or other secrets to GitHub.

### 4. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

Flyway manages database migrations when the application starts.

---

## 🚀 Future Scope

ReVive can be extended with features such as:

- Community engagement and improved user interaction.
- Better listing discovery and filtering.
- Enhanced AI-powered reuse suggestions.
- Usage analytics and platform statistics.
- Additional accessibility and language support.

---

## 🤝 Contributing

Suggestions, feedback, and contributions are welcome!

If you have ideas that can improve ReVive or make resource sharing easier, feel free to explore the repository and share your suggestions.

**GitHub Repository:**  
https://github.com/shivansh1512x/ReVive

---

## 💚 Our Vision

We believe that useful things should not go to waste when someone else can benefit from them.

Every shared item can create an opportunity to help someone and make better use of available resources.

### ♻️ ReVive – Have It? Share It. Need It? Take It.

**Give Things a Second Life!**
