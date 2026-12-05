package com.nexa.assistant.ui.screens

data class GuideSection(val title: String, val body: String)

val GUIDE_LANGS = listOf("en" to "English", "ur" to "اردو", "rur" to "Roman Urdu", "hi" to "हिन्दी")

private val EN = listOf(
    GuideSection(
        "1. Start here",
        "Open Nexa, enter your access code, then paste a free Gemini API key (Settings > API keys & bundles > Get a free key). " +
            "Then type or speak to Nexa. Use the five tabs at the bottom: Chat, Talk, Control, Log, Settings."
    ),
    GuideSection(
        "2. Give Nexa access",
        "Open Settings > Permissions & control. Each ability has its own switch (calls, contacts, SMS, apps, device controls, screen control, notifications, system settings, memory). " +
            "Turn on what you want. Android will also ask you for permission - tap Allow. Tap \"Allow everything\" for full power."
    ),
    GuideSection(
        "3. Screen control (Accessibility)",
        "This lets Nexa read the screen, tap, type, scroll and send WhatsApp messages. " +
            "On Android 13 and newer: Settings > Apps > Nexa > the 3-dot menu > \"Allow restricted settings\". " +
            "Then Settings > Accessibility > Nexa > turn it ON. The same page in Nexa shows a button that takes you there."
    ),
    GuideSection(
        "4. Talking to Nexa",
        "Tap the Talk tab for a live conversation: you speak, Nexa works and answers, then listens again. " +
            "Tap the orb to interrupt. For \"Hey Nexa\": Settings > Voice & wake word > turn on \"Always listen\" and press OK. " +
            "Allow the microphone and notifications, and in the same page tap \"Allow background running\"."
    ),
    GuideSection(
        "5. What you can ask",
        "Call or text a contact. Open any app. Set alarms and timers. Torch, volume, brightness. Search the web or YouTube. Navigate with Maps. " +
            "Read your screen or notifications. Send a WhatsApp message. Remember facts about you. " +
            "Example: \"Open WhatsApp and message Ali that I'm late\"."
    ),
    GuideSection(
        "6. API keys and bundles",
        "A bundle holds up to 10 keys. Create several bundles; when one is used up Nexa switches to the next one automatically. " +
            "Use \"Add many\" to paste many keys at once, or make an unlimited bundle."
    ),
    GuideSection(
        "7. You stay in control",
        "Switch any ability off and the AI will not even know it exists. In Settings > Safety you can make Nexa ask Allow / Deny before every action, or only for some abilities. " +
            "Everything it did is listed in the Log tab."
    ),
    GuideSection(
        "8. If something goes wrong",
        "\"App blocked\" when installing: turn off Play Protect scanning for a moment. " +
            "Voice stops in the background: allow background running and set Nexa to Auto-start / No restrictions in the phone's battery settings. " +
            "A task fails: open Settings > Diagnostics, copy the log and send it for help."
    )
)

private val UR = listOf(
    GuideSection(
        "1. شروعات",
        "نیکسا کھولیں، ایکسس کوڈ ڈالیں، پھر مفت Gemini API Key پیسٹ کریں (Settings > API keys & bundles)۔ " +
            "اس کے بعد لکھ کر یا بول کر بات کریں۔ نیچے پانچ ٹیبز ہیں: Chat، Talk، Control، Log، Settings۔"
    ),
    GuideSection(
        "2. نیکسا کو اجازتیں دیں",
        "Settings > Permissions & control میں جائیں۔ ہر ابلیٹی کا الگ سوئچ ہے (کال، کانٹیکٹس، SMS، ایپس، ڈیوائس، اسکرین کنٹرول، نوٹیفکیشنز، سسٹم سیٹنگز، میموری)۔ " +
            "جو چاہیں آن کریں۔ اینڈرائیڈ بھی اجازت مانگے گا، Allow دبائیں۔ مکمل طاقت کے لیے \"Allow everything\" دبائیں۔"
    ),
    GuideSection(
        "3. اسکرین کنٹرول (Accessibility)",
        "اس سے نیکسا اسکرین پڑھ سکتی ہے، ٹیپ اور ٹائپ کر سکتی ہے اور WhatsApp میسج بھیج سکتی ہے۔ " +
            "اینڈرائیڈ 13 اور نئے فون پر: Settings > Apps > Nexa > تین نقطے > \"Allow restricted settings\"۔ " +
            "پھر Settings > Accessibility > Nexa کو آن کریں۔ نیکسا کے اندر اجازتوں کے صفحے پر وہاں لے جانے والا بٹن بھی ہے۔"
    ),
    GuideSection(
        "4. نیکسا سے بات",
        "لائیو بات کے لیے Talk ٹیب کھولیں: آپ بولتے ہیں، نیکسا کام کر کے جواب دیتی ہے، پھر دوبارہ سنتی ہے۔ Orb پر ٹیپ کر کے اسے روک سکتے ہیں۔ " +
            "\"Hey Nexa\" کے لیے: Settings > Voice & wake word میں \"Always listen\" آن کریں اور OK دبائیں۔ " +
            "مائیک اور نوٹیفکیشن کی اجازت دیں، اور اسی صفحے پر \"Allow background running\" دبائیں۔"
    ),
    GuideSection(
        "5. آپ کیا کہہ سکتے ہیں",
        "کسی کو کال یا SMS۔ کوئی بھی ایپ کھولنا۔ الارم اور ٹائمر۔ ٹارچ، آواز، برائٹنس۔ ویب یا یوٹیوب پر سرچ۔ نقشے سے راستہ۔ " +
            "اسکرین یا نوٹیفکیشن پڑھنا۔ WhatsApp میسج بھیجنا۔ آپ کے بارے میں باتیں یاد رکھنا۔ " +
            "مثال: \"واٹس ایپ کھولو اور علی کو لکھو کہ میں دیر سے آؤں گا\"۔"
    ),
    GuideSection(
        "6. API Keys اور بنڈلز",
        "ایک بنڈل میں 10 تک Keys رکھ سکتے ہیں۔ کئی بنڈل بنائیں؛ ایک ختم ہو تو نیکسا خود اگلے پر چلی جاتی ہے۔ " +
            "ایک ساتھ کئی Keys کے لیے \"Add many\" استعمال کریں، یا unlimited بنڈل بنائیں۔"
    ),
    GuideSection(
        "7. کنٹرول آپ کے پاس",
        "کسی ابلیٹی کا سوئچ بند کریں تو AI کو اس کا پتا ہی نہیں چلتا۔ Settings > Safety میں ہر کام سے پہلے Allow/Deny پوچھنے کا آپشن ہے، یا صرف کچھ کاموں کے لیے۔ " +
            "جو کچھ نیکسا نے کیا وہ Log ٹیب میں لکھا ہوتا ہے۔"
    ),
    GuideSection(
        "8. مسئلہ آئے تو",
        "انسٹال پر \"App blocked\": Play Protect کی اسکیننگ کچھ دیر بند کریں۔ " +
            "بیک گراؤنڈ میں آواز رک جائے: Allow background running دیں اور فون کی بیٹری سیٹنگز میں Nexa کو Auto-start / No restrictions کریں۔ " +
            "کوئی کام ناکام ہو: Settings > Diagnostics سے لاگ کاپی کر کے مدد کے لیے بھیجیں۔"
    )
)

private val RUR = listOf(
    GuideSection(
        "1. Shuru kaise karein",
        "Nexa kholein, access code dalein, phir free Gemini API key paste karein (Settings > API keys & bundles). " +
            "Uske baad likh kar ya bol kar baat karein. Neeche paanch tabs hain: Chat, Talk, Control, Log, Settings."
    ),
    GuideSection(
        "2. Nexa ko ijazat (access) dein",
        "Settings > Permissions & control mein jayein. Har kaam ka alag switch hai (call, contacts, SMS, apps, device controls, screen control, notifications, system settings, memory). " +
            "Jo chahiye on karein. Android bhi ijazat mangega, Allow dabayein. Poori taaqat ke liye \"Allow everything\" dabayein."
    ),
    GuideSection(
        "3. Screen control (Accessibility)",
        "Isse Nexa screen parh sakti hai, tap aur type kar sakti hai, aur WhatsApp message bhej sakti hai. " +
            "Android 13 ya naye phone par: Settings > Apps > Nexa > teen nuqtay > \"Allow restricted settings\". " +
            "Phir Settings > Accessibility > Nexa ko ON karein. Nexa ke permissions page par wahan le jane wala button bhi hai."
    ),
    GuideSection(
        "4. Nexa se baat",
        "Live baat ke liye Talk tab kholein: aap bolte hain, Nexa kaam karke jawab deti hai, phir dobara sunti hai. Orb par tap karke use rok sakte hain. " +
            "\"Hey Nexa\" ke liye: Settings > Voice & wake word mein \"Always listen\" on karein aur OK dabayein. " +
            "Mic aur notifications ki ijazat dein, aur usi page par \"Allow background running\" dabayein."
    ),
    GuideSection(
        "5. Aap kya keh sakte hain",
        "Kisi ko call ya SMS. Koi bhi app kholna. Alarm aur timer. Torch, awaaz, brightness. Web ya YouTube par search. Maps se rasta. " +
            "Screen ya notifications parhna. WhatsApp message bhejna. Aapke baare mein baatein yaad rakhna. " +
            "Misaal: \"WhatsApp kholo aur Ali ko likho ke main late aaunga\"."
    ),
    GuideSection(
        "6. API keys aur bundles",
        "Ek bundle mein 10 tak keys rakh sakte hain. Kai bundles banayein; ek khatam ho to Nexa khud agle par chali jati hai. " +
            "Ek saath kai keys ke liye \"Add many\" use karein, ya unlimited bundle banayein."
    ),
    GuideSection(
        "7. Control aapke paas",
        "Kisi kaam ka switch band karein to AI ko uska pata hi nahi chalta. Settings > Safety mein har kaam se pehle Allow/Deny poochne ka option hai, ya sirf kuch kaamon ke liye. " +
            "Nexa ne jo kuch kiya woh Log tab mein likha hota hai."
    ),
    GuideSection(
        "8. Masla aaye to",
        "Install par \"App blocked\": Play Protect ki scanning thori der band karein. " +
            "Background mein awaaz ruk jaye: Allow background running dein aur phone ki battery settings mein Nexa ko Auto-start / No restrictions karein. " +
            "Koi kaam fail ho: Settings > Diagnostics se log copy karke madad ke liye bhejein."
    )
)

private val HI = listOf(
    GuideSection(
        "1. शुरुआत",
        "Nexa खोलें, एक्सेस कोड डालें, फिर मुफ़्त Gemini API Key पेस्ट करें (Settings > API keys & bundles)। " +
            "इसके बाद लिखकर या बोलकर बात करें। नीचे पाँच टैब हैं: Chat, Talk, Control, Log, Settings।"
    ),
    GuideSection(
        "2. Nexa को अनुमति दें",
        "Settings > Permissions & control में जाएँ। हर क्षमता का अलग स्विच है (कॉल, कॉन्टैक्ट्स, SMS, ऐप्स, डिवाइस कंट्रोल, स्क्रीन कंट्रोल, नोटिफ़िकेशन, सिस्टम सेटिंग्स, मेमोरी)। " +
            "जो चाहें ऑन करें। एंड्रॉइड भी अनुमति माँगेगा, Allow दबाएँ। पूरी ताकत के लिए \"Allow everything\" दबाएँ।"
    ),
    GuideSection(
        "3. स्क्रीन कंट्रोल (Accessibility)",
        "इससे Nexa स्क्रीन पढ़ सकती है, टैप और टाइप कर सकती है और WhatsApp मैसेज भेज सकती है। " +
            "एंड्रॉइड 13 और नए फ़ोन पर: Settings > Apps > Nexa > तीन बिंदु > \"Allow restricted settings\"। " +
            "फिर Settings > Accessibility > Nexa को ऑन करें। Nexa के परमिशन पेज पर वहाँ ले जाने वाला बटन भी है।"
    ),
    GuideSection(
        "4. Nexa से बात",
        "लाइव बातचीत के लिए Talk टैब खोलें: आप बोलते हैं, Nexa काम करके जवाब देती है, फिर दोबारा सुनती है। Orb पर टैप करके रोक सकते हैं। " +
            "\"Hey Nexa\" के लिए: Settings > Voice & wake word में \"Always listen\" ऑन करें और OK दबाएँ। " +
            "माइक और नोटिफ़िकेशन की अनुमति दें, और उसी पेज पर \"Allow background running\" दबाएँ।"
    ),
    GuideSection(
        "5. आप क्या कह सकते हैं",
        "किसी को कॉल या SMS। कोई भी ऐप खोलना। अलार्म और टाइमर। टॉर्च, आवाज़, ब्राइटनेस। वेब या यूट्यूब पर खोज। मैप्स से रास्ता। " +
            "स्क्रीन या नोटिफ़िकेशन पढ़ना। WhatsApp मैसेज भेजना। आपके बारे में बातें याद रखना। " +
            "उदाहरण: \"WhatsApp खोलो और अली को लिखो कि मैं देर से आऊँगा\"।"
    ),
    GuideSection(
        "6. API Keys और बंडल",
        "एक बंडल में 10 तक Keys रख सकते हैं। कई बंडल बनाएँ; एक खत्म हो तो Nexa अपने आप अगले पर चली जाती है। " +
            "एक साथ कई Keys के लिए \"Add many\" इस्तेमाल करें, या unlimited बंडल बनाएँ।"
    ),
    GuideSection(
        "7. कंट्रोल आपके पास",
        "किसी क्षमता का स्विच बंद करें तो AI को उसका पता ही नहीं चलता। Settings > Safety में हर काम से पहले Allow/Deny पूछने का विकल्प है, या सिर्फ़ कुछ कामों के लिए। " +
            "Nexa ने जो कुछ किया वह Log टैब में लिखा होता है।"
    ),
    GuideSection(
        "8. समस्या आए तो",
        "इंस्टॉल पर \"App blocked\": Play Protect की स्कैनिंग कुछ देर बंद करें। " +
            "बैकग्राउंड में आवाज़ रुक जाए: Allow background running दें और फ़ोन की बैटरी सेटिंग्स में Nexa को Auto-start / No restrictions करें। " +
            "कोई काम फ़ेल हो: Settings > Diagnostics से लॉग कॉपी करके मदद के लिए भेजें।"
    )
)

fun guideFor(code: String): List<GuideSection> = when (code) {
    "ur" -> UR
    "rur" -> RUR
    "hi" -> HI
    else -> EN
}

fun guideText(code: String, title: String = "Nexa User Guide"): String =
    title + "\n\n" + guideFor(code).joinToString("\n\n") { it.title + "\n" + it.body }
