# BattFake

Application Android minimaliste (**100 % graphique**, **sans root**, **sans Internet**) permettant d'afficher **n'importe quel pourcentage de batterie** (`-2%`, `10%`, `50%`, `100%`, `999%`, `10000%`, etc.) **devant** la vraie icône de batterie dans la barre d'état.

> **Télécharger la dernière version (`v1.3.0`) :**  
> [BattFake-1.3.0.apk](https://github.com/raylix2-hue/BattFake/releases/download/v1.3.0/BattFake-1.3.0.apk) — [Toutes les releases](https://github.com/raylix2-hue/BattFake/releases)

---

## Pourquoi cette application ?

BattFake est une application **purement visuelle** (blague / personnalisation / capture d'écran) : elle **ne modifie pas** le niveau réel de la batterie, ni le système Android.

Elle a été conçue pour fonctionner sur **Android 8 à 16** (y compris **Xiaomi / Redmi / HyperOS**) **sans déverrouiller le bootloader** et **sans root**.

---

## Fonctionnalités

- **Valeur libre** : affiche n'importe quel nombre négatif ou énorme (`-2`, `10`, `50`, `100`, `10000`, etc.) avec raccourcis rapides.
- **Jauge dynamique automatique** :
  - `≤ 15%` ou négatif → **rouge** (`#FF3B30`)
  - `16% – 29%` → **orange** (`#FF9500`)
  - `≥ 30%` → **vert** (`#34C759`)
  - Remplissage proportionnel (`50%` = moitié pleine, `10%` = 10 % pleine, `100%+` = pleine).
- **Fond mat opaque par défaut** (transparent uniquement avec l'option **`Transp.`**).
- **Contours nets et lisses** grâce au masquage anti-aliasé `PorterDuff SRC_IN`.
- **3 styles** : `Pastille`, `Icône`, `Texte`.
- **4 modes couleur** : `Auto`, `Blanc`, `Noir`, `Transp.`.
- **Options** : icône de charge (`Éclair`), fond de masquage (`Fond`), position `X / Y` et `Taille` réglables en direct.
- **Interface crémeuse minimaliste** (`#FAF8F4`), sans bordures noires ni texte superflu.

---

## Pourquoi la permission d'Accessibilité est-elle utilisée ?

Depuis **Android 12+** (et sur **HyperOS / MIUI**), les fenêtres flottantes classiques (`SYSTEM_ALERT_WINDOW`) sont **forcées derrière la barre d'état** : il est impossible de recouvrir la vraie icône de batterie avec un overlay normal sans root.

Le seul mécanisme Android non-root autorisé à dessiner **au-dessus de la barre d'état** est **`TYPE_ACCESSIBILITY_OVERLAY`**, qui passe par un service d'Accessibilité.

### Sécurité et vie privée
- **Aucune permission `INTERNET`** : l'application ne peut envoyer aucune donnée.
- **`canRetrieveWindowContent="false"`** : l'application **ne lit aucun contenu** affiché à l'écran.
- **`onAccessibilityEvent` vide** : aucun événement d'interface n'est collecté ou analysé.
- **Open source** : l'intégralité du code est vérifiable dans ce dépôt (`app/src/main/java/com/raylix/battfake/`).

---

## Installation et activation

### 1. Installer l'APK
Télécharge et installe [`BattFake-1.3.0.apk`](https://github.com/raylix2-hue/BattFake/releases/download/v1.3.0/BattFake-1.3.0.apk).

### 2. Si Google Play Protect bloque l'installation
Depuis Android 14, Google Play Protect bloque automatiquement les APK installés hors Play Store qui déclarent un service d'Accessibilité (`BIND_ACCESSIBILITY_SERVICE`), quel que soit leur code.

Pour installer l'APK en toute sécurité :
1. Ouvre le **Google Play Store** → photo de profil (en haut à droite) → **Play Protect** → icône engrenage **⚙️**.
2. Désactive temporairement **« Analyser les applis avec Play Protect »**.
3. Installe **`BattFake-1.3.0.apk`**.
4. **Réactive Play Protect** immédiatement après l'activation de l'application.

### 3. Activer BattFake dans Accessibilité
1. Ouvre **BattFake** et appuie sur **Activer**.
2. *(Android 13+ / HyperOS uniquement)* Si **BattFake** est grisé avec la mention **« Paramètre restreint »** :
   - Va dans **Paramètres → Applications → BattFake → ⋮ (en haut à droite) → Autoriser les paramètres restreints**.
   - Retourne dans les paramètres d'**Accessibilité**.
3. Va dans **Applications téléchargées → BattFake → Activer**.
4. Reviens dans **BattFake** pour choisir le pourcentage, le style, la taille et aligner la pastille avec `X` / `Y`.

---

## Comment désactiver BattFake ?

### Option A — Masquer temporairement (sans couper le service)
1. Ouvre **BattFake**.
2. Appuie sur **Masquer**.  
La fausse batterie disparaît immédiatement ; tu peux la réafficher en un appui sur **Afficher**.

### Option B — Désactiver complètement le service d'Accessibilité
1. Va dans **Paramètres → Paramètres supplémentaires → Accessibilité → Applications téléchargées → BattFake**.
2. Désactive l'interrupteur **Utiliser BattFake**.  
Le service est entièrement arrêté et ne consomme plus aucune ressource.

### Option C — Désinstaller définitivement
Maintiens l'icône **BattFake** → **Désinstaller** (ou via **Paramètres → Applications → BattFake → Désinstaller**).  
La vraie icône de batterie redevient visible instantanément et aucun paramètre système n'est modifié.

---

## Permissions demandées

| Permission / Composant | Raison |
| :--- | :--- |
| `BIND_ACCESSIBILITY_SERVICE` | Afficher l'overlay `TYPE_ACCESSIBILITY_OVERLAY` **au-dessus** de la barre d'état sans root. |
| `INTERNET` | **Non demandée.** |
| Lecture d'écran (`canRetrieveWindowContent`) | **Désactivée (`false`).** |
| Stockage / Contacts / Localisation | **Non demandées.** |

---

## Compiler soi-même

Le projet se compile sans Gradle lourd avec le SDK Android standard (`aapt2`, `javac`, `d8`, `zipalign`, `apksigner`) :

```bash
chmod +x build_apk.sh
./build_apk.sh
```

L'APK signé est généré dans `build/BattFake-1.3.0.apk`.

Un workflow GitHub Actions (`.github/workflows/build_release.yml`) compile et publie automatiquement chaque release sur GitHub.

---

## Structure du projet

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/raylix/battfake/
│   ├── MainActivity.java                 # Interface crémeuse minimaliste
│   ├── BatteryAccessibilityService.java  # Overlay TYPE_ACCESSIBILITY_OVERLAY
│   ├── BatteryBadgeView.java             # Rendu Canvas mat anti-aliasé (SRC_IN)
│   └── Prefs.java                        # Préférences locales
└── res/
    ├── drawable/                         # Logo adaptatif minimaliste
    ├── mipmap-anydpi-v26/                # Icônes lanceur
    ├── values/                           # Thème crémeux et chaînes FR
    └── xml/accessibility_service_config.xml
```
