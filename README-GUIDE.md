# Ali — Akbar ka apna voice assistant (Android app)

Ali (larke ki awaaz) / Rabiya (larki ki awaaz) — bol kar hukum do, Ali screen dekh kar kaam karega.
Ye project **coding se tayyar** hai. APK banana aur phone me lagana tumhe khud karna hoga — tareeqa neeche hai, bilkul free.

---

## Ali kya kar sakta hai
- Awaaz se hukum sunna (Urdu / Roman Urdu)
- Apps kholna: "WhatsApp kholo", "YouTube kholo", "Facebook kholo"
- Screen par likha dhoond kar dabana: "Send dabao", "Search dabao"
- Likhna: "Likho Assalam-o-Alaikum" (jahan cursor ho wahan likh dega)
- Scroll: "Neeche karo", "Upar karo"
- Message tayyar karna: "WhatsApp par message bhejo" — number aur baat pooch kar WhatsApp khol dega
- Call: "Call karo 0300..." — number mila dega
- Torch: "Torch jalao / band karo"
- Timer: "Timer lagao 5 minute"
- Screen dekhna (tumhari ijazat se): screen ki tasveer le kar us par likha parh sakta hai (OCR)

## Hifazat ki baatein (zaroor parho)
1. Ye app **sirf apne phone** me lagao.
2. **Accessibility permission kisi ajnabi ki app ko kabhi mat do.** Ye permission screen dekhne aur dabane ki taqat deti hai. Sirf apni banayi hui Ali app ko do.
3. Apna AnyDesk number, OTP, ya bank ki maloomat kisi ko mat do.
4. Ali jo kare, screen par nazar rakho. Galat lage to "Band karo" bolo ya app band kar do.

---

## Tareeqa 1 — Android Studio se APK banana (asaan, computer chahiye)
1. Computer par **Android Studio** free download karo: https://developer.android.com/studio
2. Android Studio kholo → **Open** → ye `ali-app` wala folder chuno.
3. Thodi der ruko, Android Studio khud zaroori cheezein download karega (internet chahiye).
4. Upar menu: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
5. Neeche "locate" ka link ayega — wahan `app-debug.apk` milegi.
6. Ye APK apne phone me bhejo (USB / WhatsApp) aur phone me khol kar **Install** dabao.
   - Phone pooche "unknown app install karun?" to **Allow / Ijazat do** dabao. Ye sirf apni banayi app ke liye hai.

## Tareeqa 2 — Sirf phone se (Termux)
Phone par bhi ban sakta hai lekin mushkil aur slow hai:
1. Play Store se **Termux** lagao.
2. Termux me likho: `pkg install openjdk-17 gradle kotlin`
3. `ali-app` folder phone me rakho, phir: `cd ali-app && gradle assembleDebug`
4. APK `app/build/outputs/apk/debug/` me milegi.
> Mashwara: computer wala tareeqa asaan hai. Kisi dost ke computer se bhi bana sakte ho.

---

## Phone me ijazat (permissions) dena
App kholne par Ali khud mange ga, ek ek karke do:
1. **Mic ki ijazat** — awaaz sunne ke liye. "Allow" dabao.
2. **Accessibility** — screen dekhne/dabane ke liye:
   Settings → Accessibility → Installed apps → **Ali** → **On** karo → Allow.
3. **Screen capture** — jab "screen dekho" bolo ge, phone pooche ga "Start recording?" → **Start now** dabao.
   Ye har dafa phone khud poochta hai, ye hifazat hai.
4. **Torch/Camera** — torch ke liye ijazat mange to Allow kar do.

## Istemaal
1. Ali app kholo.
2. Bara gola button dabao, bolo: **"Ali"** ya seedha hukum: "WhatsApp kholo".
3. Rabiya chahiye to **RABIYA** button dabao ya bolo "Rabiya se baat karo".
4. Hukum ki misaalein:
   - "WhatsApp kholo" / "YouTube me naat chalao"
   - "Send dabao" / "Search dabao"
   - "Likho kal ana hai"
   - "Neeche karo" / "Upar karo" / "Wapas jao" / "Home jao"
   - "Call karo 03001234567"
   - "Torch jalao" / "Timer lagao paanch minute"
   - "Screen dekho" — Ali screen par likha parh kar sunayega
   - "Band karo" — Ali ruk jayega

## Masla aye to
- **Awaaz nahi sunta:** Mic ki ijazat check karo; internet on rakho (Urdu pehchan ke liye).
- **Screen par nahi dabata:** Accessibility me Ali On hai ya nahi, check karo.
- **Install nahi hota:** Play Protect roke to "Install anyway" dabao — ye tumhari apni app hai. Baad me Play Protect wapas on kar do.
- **Galat dabata hai:** Pehle screen par sahi lafz dekho, phir wahi bolo, masalan "Send dabao".

---
*Ali Akbar ke liye banaya gaya hai. Full free, koi limit nahi.*
