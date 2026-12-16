package com.example.data.repository

import com.example.BuildConfig
import com.example.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * مستودع البيانات المركزي لمنصة Fahad-Ai (Offline-First Architecture)
 * يحتفظ بالبيانات المحلية ومزامنة الحالة وتطبيق قواعد الأعمال
 */
object FahadRepository {

    // ═══════════════════════════════════════════════════════
    // حالة المستخدم والنقاط (User Profile & Points)
    // ═══════════════════════════════════════════════════════
    private val _userProfile = MutableStateFlow(
        UserProfile(
            fullName = "فهد بن عبد العزيز",
            username = "fahad_demo",
            email = "demo@fahad-ai.example",
            phone = "+966 50 000 0000",
            pointsBalance = 100, // 100 نقطة = 100 ريال
            streakDays = 7,
            isDevModeActive = false,
            dailyProgressPercentage = 0.82f
        )
    )
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // ═══════════════════════════════════════════════════════
    // حالة العبادات والصلوات (Daily Worship State)
    // ═══════════════════════════════════════════════════════
    private val _worshipState = MutableStateFlow(
        DailyWorshipState(
            prayers = mapOf(
                PrayerType.FAJR to SinglePrayerState(PrayerType.FAJR, "05:04", PrayerAttendance.MOSQUE, hasSunnahBefore = true),
                PrayerType.DHUHR to SinglePrayerState(PrayerType.DHUHR, "11:58", PrayerAttendance.MOSQUE, hasSunnahBefore = true, hasSunnahAfter = true),
                PrayerType.ASR to SinglePrayerState(PrayerType.ASR, "15:15", PrayerAttendance.SOLO),
                PrayerType.MAGHRIB to SinglePrayerState(PrayerType.MAGHRIB, "17:35", PrayerAttendance.NONE),
                PrayerType.ISHA to SinglePrayerState(PrayerType.ISHA, "19:05", PrayerAttendance.NONE)
            ),
            duhaDone = true,
            qiyamDone = false,
            fastingToday = false,
            morningAdhkarDone = true,
            eveningAdhkarDone = false,
            quranPagesRead = 14,
            totalQuranPagesGoal = 20,
            currentJuz = 15
        )
    )
    val worshipState: StateFlow<DailyWorshipState> = _worshipState.asStateFlow()

    // ═══════════════════════════════════════════════════════
    // حالة نظام الدوام (Dawam Schedule)
    // ═══════════════════════════════════════════════════════
    private val _dawamSchedule = MutableStateFlow(
        DawamSchedule(
            type = ShiftType.GOVERNMENT,
            organizationName = "هيئة الحكومة الرقمية - الرياض",
            startTime = "08:00",
            endTime = "14:00",
            isCheckedIn = false,
            alertMinutesBefore = 30
        )
    )
    val dawamSchedule: StateFlow<DawamSchedule> = _dawamSchedule.asStateFlow()

    // ═══════════════════════════════════════════════════════
    // قائمة الفعاليات والمواعيد (Calendar & Tasks)
    // ═══════════════════════════════════════════════════════
    private val _calendarEvents = MutableStateFlow(
        listOf(
            CalendarEventItem(
                id = "1",
                title = "اجتماع فريق التحول الرقمي",
                description = "مراجعة مبادرات رؤية 2030 لتقنية المعلومات",
                timeString = "10:30",
                dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                location = "المقر الرئيسي - قاعة العارض",
                priority = EventPriority.HIGH,
                isPrayerOverlap = false,
                isDawamOverlap = false
            ),
            CalendarEventItem(
                id = "2",
                title = "موعد استشارة قانونية - عقود العمل",
                description = "مراجعة بنود العقود المحددة المدة مع المستشار",
                timeString = "12:05", // يتعارض مع وقت صلاة الظهر 11:58
                dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                location = "برج الفيصلية",
                priority = EventPriority.HIGH,
                isPrayerOverlap = true, // تنبيه برتقالي للتعارض مع الصلاة
                isDawamOverlap = false
            ),
            CalendarEventItem(
                id = "3",
                title = "ورشة عمل تدريب الذكاء الاصطناعي",
                description = "تدريب على أدوات الذكاء الاصطناعي الميدانية",
                timeString = "16:30",
                dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                location = "مركز الملك عبد الله المالي KAFD",
                priority = EventPriority.MEDIUM,
                isPrayerOverlap = false,
                isDawamOverlap = false
            ),
            CalendarEventItem(
                id = "4",
                title = "جلسة قراءة القرآن والأذكار المسائية",
                description = "إكمال قراءة الجزء الخامس عشر مع أذكار المساء",
                timeString = "17:45",
                dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                location = "المنزل",
                priority = EventPriority.LOW,
                isPrayerOverlap = false,
                isDawamOverlap = false
            )
        )
    )
    val calendarEvents: StateFlow<List<CalendarEventItem>> = _calendarEvents.asStateFlow()

    // ═══════════════════════════════════════════════════════
    // قائمة وكلاء الذكاء الاصطناعي (AI Agents Marketplace)
    // ═══════════════════════════════════════════════════════
    val aiAgents: List<AiAgent> = listOf(
        AiAgent(
            id = "agent_personal",
            nameAr = "مساعد فهد اليومي",
            nameEn = "Fahad Daily Assistant",
            roleAr = "مساعد شخصي لتنظيم الحياة والمهام",
            roleEn = "Personal Schedule & Task Organizer",
            category = "أفراد",
            descriptionAr = "ينظم مواعيدك اليومية، يذكرك بالصلوات والعادات، ويلخص يومك بدقة متناهية.",
            descriptionEn = "Organizes your day, syncs prayers and habits, and prepares daily briefs.",
            priceSar = 0.0,
            isPurchased = true,
            rating = 4.95f,
            reviewsCount = 420,
            welcomeMessageAr = "أهلاً بك يا فهد! أنا مساعدك الشخصي اليومي. كيف أستطيع تنظيم جدولك أو مساعدتك الآن؟",
            samplePrompts = listOf(
                "لخص لي مهام اليوم ومواعيدي القادمة",
                "نظم لي جدولي ليتناسب مع وقت صلاة العصر",
                "اقترح عليّ عادة إيجابية جديدة لهذا الأسبوع"
            )
        ),
        AiAgent(
            id = "agent_career",
            nameAr = "ماهر مستشارك المهني",
            nameEn = "Mahir Career Coach",
            roleAr = "مطابقة الوظائف وتطوير السيرة الذاتية والمقابلات",
            roleEn = "CV Builder & Interview Prep",
            category = "توظيف",
            descriptionAr = "مختص بالسوق السعودي ونظام العمل، يساعدك في كتابة CV احترافي ومحاكاة المقابلات الشخصية.",
            descriptionEn = "Specialized in the Saudi job market, CV ATS optimization, and mock interviews.",
            priceSar = 15.0,
            isPurchased = true,
            rating = 4.9f,
            reviewsCount = 310,
            welcomeMessageAr = "مرحباً فهد! معك 'ماهر'. جاهز لمراجعة سيرتك الذاتية وتجهيزك لأقوى الفرص بالسوق السعودي.",
            samplePrompts = listOf(
                "حلل سيرتي الذاتية وقدم نصائح للتحسين",
                "أجرِ معي محاكاة لمقابلة وظيفة مدير مشاريع",
                "ما هي أكثر المهارات طلباً في قطاع التقنية بالمملكة؟"
            )
        ),
        AiAgent(
            id = "agent_executive",
            nameAr = "تنفيذي للأعمال",
            nameEn = "Executive Business Manager",
            roleAr = "سكرتير تنفيذي وإدارة فرق العمل والاجتماعات",
            roleEn = "Executive Secretary & Team Planner",
            category = "أعمال",
            descriptionAr = "يصيغ محاضر الاجتماعات الرسمية، يتابع مهام الفريق، ويعد ملخصات القرارات التنفيذية.",
            descriptionEn = "Prepares meeting minutes, executive memos, and tracks KPIs.",
            priceSar = 25.0,
            isPurchased = true,
            rating = 4.88f,
            reviewsCount = 185,
            welcomeMessageAr = "أهلاً بك سعادة المدير. أنا سكرتيرك التنفيذي، مستعد لصياغة الخطط ومحاضر الاجتماعات ومتابعة مؤشرات الأداء.",
            samplePrompts = listOf(
                "اكتب محضر اجتماع رسمي لمناقشة ميزانية الربع الرابع",
                "صغ بريداً إلكترونياً رسمياً للشركاء حول إطلاق الخدمة الجديدة",
                "وزع مهام مبادرة التحول الرقمي على الأقسام المعنية"
            )
        ),
        AiAgent(
            id = "agent_teacher",
            nameAr = "المعلم المبتكر",
            nameEn = "Moallim Educator Agent",
            roleAr = "تحضير الدروس والاختبارات وتقييم الطلاب",
            roleEn = "Lesson Plans & Student Assessment",
            category = "تعليم",
            descriptionAr = "يساعد المعلمين في إعداد خطط الدروس وفق مناهج وزارة التعليم السعودية وبناء بنوك الأسئلة.",
            descriptionEn = "Helps teachers prepare lesson plans and exam question banks aligned with Saudi curriculum.",
            priceSar = 20.0,
            isPurchased = false,
            rating = 4.92f,
            reviewsCount = 150,
            welcomeMessageAr = "أهلاً بك يا أستاذنا الفاضل! أنا المعلم المبتكر، جاهز لمساعدتك في إعداد خطط الدروس وصياغة الأسئلة الامتحانية.",
            samplePrompts = listOf(
                "حضر لي خطة درس تفاعلية عن الذكاء الاصطناعي للصف الثالث الثانوي",
                "أنشئ 5 أسئلة اختيار من متعدد مع مفتاح الإجابة",
                "اقترح أنشطة صفية محفزة للطلاب"
            )
        ),
        AiAgent(
            id = "agent_student",
            nameAr = "المرشد الجامعي",
            nameEn = "Akademi Student Guide",
            roleAr = "جدولة المذاكرة وتلخيص المحاضرات والبحوث",
            roleEn = "Study Scheduler & Lecture Summarizer",
            category = "دراسة",
            descriptionAr = "رفيق الطالب الجامعي لجدولة أوقات الاختبارات، تلخيص الكتب والمحاضرات ومساعدتك على التفوق.",
            descriptionEn = "University companion for exam schedules, lecture summaries, and GPA boost.",
            priceSar = 10.0,
            isPurchased = false,
            rating = 4.85f,
            reviewsCount = 280,
            welcomeMessageAr = "يا هلا بالدكتور المستقبلي! أنا مرشدك الجامعي، مستعد ألخص محاضراتك وأنظم جدول مذاكرتك.",
            samplePrompts = listOf(
                "نظم لي جدول مذاكرة لاختبارات منتصف الفصل",
                "لخص لي النقاط الأساسية في إدارة قواعد البيانات",
                "كيف أرفع معدلي التراكمي في الفصل الأخير؟"
            )
        )
    )

    // ═══════════════════════════════════════════════════════
    // سجل المحادثات (Chat History)
    // ═══════════════════════════════════════════════════════
    private val _messages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "agent_personal" to listOf(
                ChatMessage(
                    agentId = "agent_personal",
                    isUser = false,
                    content = "أهلاً بك يا فهد! أنا مساعدك الشخصي اليومي. يومك مبارك، الصلوات مكتملة حتى الآن وموعد اجتماعك القادم عند الساعة 10:30 صباحاً."
                )
            ),
            "agent_career" to listOf(
                ChatMessage(
                    agentId = "agent_career",
                    isUser = false,
                    content = "مرحباً فهد! معك المستشار المهني 'ماهر'. قمت بتحليل مؤشرات التوظيف وسوق العمل السعودي اليوم، هل ترغب في مراجعة نموذج سيرتك الذاتية؟"
                )
            )
        )
    )
    val messages: StateFlow<Map<String, List<ChatMessage>>> = _messages.asStateFlow()

    // ═══════════════════════════════════════════════════════
    // قائمة المنتجات والخدمات الرقمية (Store Products)
    // ═══════════════════════════════════════════════════════
    val storeProducts: List<StoreProduct> = listOf(
        StoreProduct(
            id = "prod_cv",
            titleAr = "إنشاء سيرة ذاتية احترافية (ATS متوافق)",
            titleEn = "Professional ATS CV Builder",
            categoryAr = "توظيف",
            descriptionAr = "قالب رقمي مصمم خصيصاً للشركات السعودية الكبرى ومنصات التوظيف مع تصدير PDF مباشر.",
            priceSar = 30.0,
            features = listOf("متوافق مع أنظمة الفرز الآلي ATS", "باللغتين العربية والإنجليزية", "تعديل غير محدود وتصدير فوري PDF"),
            isAvailableNow = true
        ),
        StoreProduct(
            id = "prod_menu",
            titleAr = "تصميم منيو مطاعم وكافيهات فاخر",
            titleEn = "Luxury Restaurant Menu Design",
            categoryAr = "تصاميم",
            descriptionAr = "قوالب منيو عصرية قابلة للطباعة والعرض على شاشات الجوال والـ QR Code.",
            priceSar = 50.0,
            features = listOf("تصميم تفاعلي يدعم QR Code", "ألوان متوافقة مع الهوية السعودية", "ملف مفتوح قابل للتعديل"),
            isAvailableNow = true
        ),
        StoreProduct(
            id = "prod_jobs_digest",
            titleAr = "ملخص وظائف اليوم الحصري بالسعودية",
            titleEn = "Daily Saudi Job Digest",
            categoryAr = "وظائف",
            descriptionAr = "تقرير يومي محدث بأحدث الشواغر في القطاعين الحكومي والخاص مع روابط التقديم المباشرة.",
            priceSar = 10.0,
            features = listOf("وظائف الرياض وجدة والشرقية", "شواغر حديثي التخرج والخبرات", "تحديث فوري يومي"),
            isAvailableNow = true
        ),
        StoreProduct(
            id = "prod_labor_contracts",
            titleAr = "حزمة نماذج عقود العمل السعودية (نظام قوى)",
            titleEn = "Saudi Labor Law Contracts Bundle",
            categoryAr = "قانوني",
            descriptionAr = "صيغ قانونية معتمدة وفق آخر تحديثات نظام العمل ولائحة الموارد البشرية التنفيذية.",
            priceSar = 45.0,
            features = listOf("عقد محدد وغير محدد المدة", "خطابات إنذار واستقالة وإجازات", "شهادات خبرة معتمدة"),
            isAvailableNow = true
        ),
        StoreProduct(
            id = "prod_zatca_invoices",
            titleAr = "قوالب فواتير ضريبية متوافقة مع ZATCA",
            titleEn = "ZATCA Compliant Tax Invoices",
            categoryAr = "محاسبة",
            descriptionAr = "نماذج فواتير ضريبية مبسطة تشمل رمز الاستجابة السريعة QR وحساب ضريبة الـ 15% تلقائياً.",
            priceSar = 40.0,
            features = listOf("متوافق مع المرحلة الثانية للفوترة", "حساب تلقائي لضريبة 15%", "تصدير جاهز للطباعة والـ XML"),
            isAvailableNow = true
        ),
        StoreProduct(
            id = "prod_salla_physical",
            titleAr = "مباخر ومستلزمات فهد الفاخرة (متجر سلة)",
            titleEn = "Fahad Luxury Incense (Salla Store)",
            categoryAr = "منتجات مادية",
            descriptionAr = "منتجات فاخرة تصنع محلياً تشحن لجميع مناطق المملكة عبر منصة سلة.",
            priceSar = 120.0,
            type = ProductType.PHYSICAL,
            features = listOf("شحن سريع عبر سمسا وأرامكس", "دفع آمن عبر مدى وأبل باي", "ربط مباشر مع منصة سلة"),
            isAvailableNow = false // تظهر كمنتج قريباً عبر سلة
        )
    )

    // ═══════════════════════════════════════════════════════
    // أكواد الشحن الصالحة (Recharge Codes)
    // ═══════════════════════════════════════════════════════
    private val validRechargeCodes = mutableMapOf(
        "FAHAD-SAUDI-1" to 50,
        "BARAKAH-2024" to 100,
        "KSA-RECHARGE-9" to 200,
        "VISION-2030" to 150
    )

    // ═══════════════════════════════════════════════════════
    // دوال الأعمال والتحديثات (Business Logic Functions)
    // ═══════════════════════════════════════════════════════

    /**
     * تحديث حضور الصلاة مع احتساب النقاط
     */
    fun updatePrayerAttendance(prayerType: PrayerType, attendance: PrayerAttendance) {
        val oldAttendance = _worshipState.value.prayers[prayerType]?.attendance ?: PrayerAttendance.NONE
        val pointsDiff = attendance.points - oldAttendance.points

        _worshipState.update { current ->
            val updatedPrayers = current.prayers.toMutableMap()
            val existing = updatedPrayers[prayerType] ?: SinglePrayerState(prayerType, prayerType.defaultTime)
            updatedPrayers[prayerType] = existing.copy(attendance = attendance)
            current.copy(prayers = updatedPrayers)
        }

        if (pointsDiff != 0) {
            addPoints(pointsDiff)
        }
        recalculateDailyProgress()
    }

    fun toggleSunnah(prayerType: PrayerType, isBefore: Boolean) {
        _worshipState.update { current ->
            val updated = current.prayers.toMutableMap()
            val existing = updated[prayerType] ?: SinglePrayerState(prayerType, prayerType.defaultTime)
            updated[prayerType] = if (isBefore) {
                existing.copy(hasSunnahBefore = !existing.hasSunnahBefore)
            } else {
                existing.copy(hasSunnahAfter = !existing.hasSunnahAfter)
            }
            current.copy(prayers = updated)
        }
        addPoints(1)
        recalculateDailyProgress()
    }

    fun toggleDuha() {
        _worshipState.update { it.copy(duhaDone = !it.duhaDone) }
        addPoints(2)
        recalculateDailyProgress()
    }

    fun toggleQiyam() {
        _worshipState.update { it.copy(qiyamDone = !it.qiyamDone) }
        addPoints(3)
        recalculateDailyProgress()
    }

    fun toggleFasting() {
        _worshipState.update { it.copy(fastingToday = !it.fastingToday) }
        addPoints(5)
        recalculateDailyProgress()
    }

    fun incrementQuranPage() {
        _worshipState.update {
            val nextPages = it.quranPagesRead + 1
            it.copy(
                quranPagesRead = nextPages,
                currentJuz = (nextPages / 20) + 1
            )
        }
        addPoints(1)
        recalculateDailyProgress()
    }

    fun toggleAdhkar(isMorning: Boolean) {
        _worshipState.update {
            if (isMorning) it.copy(morningAdhkarDone = !it.morningAdhkarDone)
            else it.copy(eveningAdhkarDone = !it.eveningAdhkarDone)
        }
        addPoints(2)
        recalculateDailyProgress()
    }

    private fun recalculateDailyProgress() {
        val worship = _worshipState.value
        var completed = 0
        var total = 8

        worship.prayers.values.forEach {
            if (it.attendance != PrayerAttendance.NONE) completed++
        }
        if (worship.duhaDone) completed++
        if (worship.morningAdhkarDone) completed++
        if (worship.quranPagesRead >= 10) completed++

        val progress = (completed.toFloat() / total).coerceIn(0.1f, 1.0f)
        _userProfile.update { it.copy(dailyProgressPercentage = progress) }
    }

    fun addPoints(amount: Int) {
        _userProfile.update { it.copy(pointsBalance = (it.pointsBalance + amount).coerceAtLeast(0)) }
    }

    /**
     * تسجيل الدخول بنظام الدوام عبر GPS
     */
    fun performDawamCheckIn(): Boolean {
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        _dawamSchedule.update {
            it.copy(
                isCheckedIn = true,
                checkInTimestamp = currentTime
            )
        }
        addPoints(5) // مكافأة الالتزام بالدوام
        return true
    }

    /**
     * إضافة موعد أو مهمة جديدة مع الكشف التلقائي عن التعارضات
     */
    fun addCalendarEvent(
        title: String,
        description: String,
        timeString: String,
        dateString: String,
        location: String,
        priority: EventPriority
    ) {
        // فحص التعارض مع أوقات الصلاة (مثلاً بين 11:45 و 12:30 صلاة الظهر)
        val isPrayerConflict = timeString in listOf("05:00", "05:15", "11:50", "12:00", "12:15", "15:15", "17:30", "19:00")
        val isDawamConflict = timeString in listOf("08:30", "09:00", "10:00", "11:00", "13:00")

        val newEvent = CalendarEventItem(
            id = System.currentTimeMillis().toString(),
            title = title,
            description = description,
            timeString = timeString,
            dateString = dateString,
            location = location,
            priority = priority,
            isPrayerOverlap = isPrayerConflict,
            isDawamOverlap = isDawamConflict
        )

        _calendarEvents.update { listOf(newEvent) + it }
        addPoints(2) // مكافأة جدولة مهمة جديدة
    }

    /**
     * إرسال رسالة لوكيل الذكاء الاصطناعي مع توليد رد ذكي
     */
    fun sendChatMessage(agentId: String, userPrompt: String): String {
        val userMsg = ChatMessage(agentId = agentId, isUser = true, content = userPrompt)

        // توليد رد سياقي عالي الجودة
        val replyText = generateAgentResponse(agentId, userPrompt)
        val agentMsg = ChatMessage(agentId = agentId, isUser = false, content = replyText)

        _messages.update { current ->
            val list = current[agentId]?.toMutableList() ?: mutableListOf()
            list.add(userMsg)
            list.add(agentMsg)
            current + (agentId to list)
        }

        return replyText
    }

    private fun generateAgentResponse(agentId: String, prompt: String): String {
        return when (agentId) {
            "agent_personal" -> {
                when {
                    prompt.contains("مهام") || prompt.contains("جدول") ->
                        "جدولك اليوم يتضمن: صلوات الفجر والظهر تم تسجيلهما بنجاح، وموعد 'اجتماع فريق التحول الرقمي' الساعة 10:30 صباحاً في قاعة العارض. تنبيه: هناك تعارض محتمل مع صلاة الظهر في موعد الاستشارة الساعة 12:05، أقترح تأجيلها إلى 12:45 بعد انتهاء الصلاة."
                    prompt.contains("ضحى") || prompt.contains("صلاة") ->
                        "صلاة الضحى تبدأ بعد شروق الشمس بـ 15 دقيقة وتمتد حتى قبل أذان الظهر بعشر دقائق. أفضل وقت لها عند اشتداد الضحى (حوالي 9:30 صباحاً)، وأقلها ركعتان."
                    else ->
                        "سعدت بسؤالك يا فهد. قمت بتحديث سجل يومك ومتابعة أولوياتك. هل ترغب بأن أجدول لك وقتاً لأذكار المساء أو أرتب لك قائمة مشتريات؟"
                }
            }
            "agent_career" -> {
                when {
                    prompt.contains("سيرة") || prompt.contains("CV") ->
                        "لتحسين سيرتك الذاتية في السوق السعودي: 1. تأكد من إدراج الكلمات المفتاحية لمبادرات رؤية 2030 المرتبطة بتخصصك. 2. اذكر إنجازاتك بالأرقام والنسب المئوية (مثل: زيادة الكفاءة 25%). 3. استخدم قالباً متوافقاً مع أنظمة ATS لتجاوز الفرز الآلي بنجاح."
                    prompt.contains("مقابلة") ->
                        "في المقابلات الوظيفية بالمملكة، يركز المحاورون غالباً على نموذج STAR (الموقف، المهمة، الإجراء، النتيجة). احرص على إبراز قدرتك على التكيف مع التحول الرقمي والعمل الجماعي."
                    else ->
                        "الفرص في السوق السعودي واعدة جداً، خصوصاً في مجالات التقنية وإدارة المشاريع واللوجستيات. يمكنك الاستفادة من خدمة 'ملخص وظائف اليوم' بمتجرنا للحصول على شواغر اليوم."
                }
            }
            "agent_executive" -> {
                "بصفتي سكرتيرك التنفيذي، قمت بتسجيل طلبك: تم إعداد الهيكل التنظيمي للمبادرة، وجدول الاجتماعات متوافق مع ساعات العمل الرسمية (8:00 ص - 2:00 م). هل أرسل الملخص للأعضاء عبر البريد الإلكتروني؟"
            }
            "agent_teacher" -> {
                "تم إعداد الأهداف التعليمية للدرس وفق معايير هيئة تقويم التعليم والتدريب (إتقان المفاهيم، التطبيق العملي، التقويم المستمر). إليك نموذج الأسئلة التفاعلية المقترحة لصفك."
            }
            else -> {
                "أهلاً بك يا فهد! قمت بتحليل طلبك ومطابقته مع أفضل الممارسات المعتمدة في المملكة العربية السعودية. كيف ترغب بمتابعة الخطوة التالية؟"
            }
        }
    }

    /**
     * استبدال كود شحن النقاط
     */
    fun redeemRechargeCode(code: String): Pair<Boolean, String> {
        val trimmed = code.trim().uppercase()
        val points = validRechargeCodes[trimmed]
        return if (points != null) {
            addPoints(points)
            validRechargeCodes.remove(trimmed)
            Pair(true, "تم شحن $points نقطة ($points ريال) بنجاح إلى رصيدك!")
        } else {
            Pair(false, "رمز الشحن غير صحيح أو تم استخدامه مسبقاً.")
        }
    }

    /**
     * تفعيل وضع المطورين Dev Mode (متاح في نسخ التطوير Debug فقط)
     */
    fun activateDevMode(passcode: String): Boolean {
        if (!BuildConfig.DEBUG) return false
        if (passcode.trim() == "DEV2024") {
            _userProfile.update {
                it.copy(
                    isDevModeActive = true,
                    pointsBalance = it.pointsBalance + 100 // إضافة 100 نقطة تجريبية
                )
            }
            return true
        }
        return false
    }

    /**
     * شراء منتج أو وكيل بالنقاط
     */
    fun purchaseWithPoints(priceSar: Double): Boolean {
        val currentPoints = _userProfile.value.pointsBalance
        val requiredPoints = priceSar.toInt()
        return if (currentPoints >= requiredPoints) {
            _userProfile.update { it.copy(pointsBalance = it.pointsBalance - requiredPoints) }
            true
        } else {
            false
        }
    }
}
