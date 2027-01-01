
package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SyrianoNavy = Color(0xFF080F20)
private val SyrianoCard = Color(0xFF101C35)
private val SyrianoCyan = Color(0xFF35D9F2)
private val SyrianoPurple = Color(0xFF9B83FF)
private val SyrianoWhite = Color(0xFFF5F7FF)
private val SyrianoSilver = Color(0xFF8997B2)
private val SyrianoGreen = Color(0xFF36D6A0)
private val SyrianoOrange = Color(0xFFF5B65D)

private data class TechTool(
    val name: String,
    val arabic: String,
    val purpose: String,
    val uses: String,
    val platforms: String,
    val install: String,
    val verify: String,
    val run: String,
    val practice: String,
    val results: String,
    val problems: String,
    val next: String
)

private data class TechDomain(
    val name: String,
    val arabic: String,
    val symbol: String,
    val description: String,
    val tools: List<TechTool>
)

private fun tool(
    name: String,
    arabic: String,
    purpose: String,
    uses: String,
    platforms: String,
    install: String,
    verify: String,
    run: String,
    practice: String,
    results: String,
    problems: String,
    next: String
) = TechTool(
    name, arabic, purpose, uses, platforms,
    install, verify, run, practice, results, problems, next
)

private val techDomains = listOf(

    TechDomain(
        "Cybersecurity", "الأمن السيبراني", "🛡",
        "حماية الأنظمة والشبكات والتطبيقات والبيانات من الهجمات والثغرات.",
        listOf(
            tool(
                "Nmap", "ماسح الشبكات",
                "أداة مفتوحة المصدر لاستكشاف الشبكات واكتشاف الأجهزة والخدمات والمنافذ.",
                "جرد الأجهزة، اكتشاف المنافذ المفتوحة، معرفة الخدمات وإصداراتها، وفحص الشبكات المصرح بها.",
                "Linux وWindows وmacOS، وتوجد إصدارات وطرق تشغيل على Android.",
                "Linux: sudo apt install nmap\nWindows: تثبيت حزمة Nmap الرسمية.\nmacOS: brew install nmap",
                "nmap --version",
                "nmap 127.0.0.1",
                "افحص جهازك المحلي أولاً، ثم شبكة مختبر تملك تصريحاً لفحصها.",
                "تعرض النتائج الأجهزة والمنافذ والخدمات المكتشفة وحالتها.",
                "تحقق من صلاحيات التشغيل، واتصال الشبكة، وتثبيت Npcap على Windows عند الحاجة.",
                "تعلم TCP وUDP، ثم خيارات الفحص واكتشاف الخدمات."
            ),
            tool(
                "Wireshark", "محلل حركة الشبكة",
                "محلل بروتوكولات يلتقط حزم الشبكة ويعرض تفاصيل الاتصال.",
                "تحليل DNS وTCP وHTTP وغيرها، واستكشاف مشاكل الشبكات.",
                "Linux وWindows وmacOS، مع قيود خاصة على Android.",
                "نزّل الحزمة المناسبة من الموقع الرسمي وثبّت متطلبات التقاط الحزم.",
                "wireshark --version",
                "wireshark",
                "التقط حركة اتصال مختبرك وافحص طلب DNS تجريبياً.",
                "يعرض البروتوكولات والحزم والعناوين والتوقيت والحقول.",
                "راجع صلاحيات التقاط الحزم وواجهة الشبكة ومكتبات الالتقاط.",
                "تعلم مرشحات العرض وتحليل TCP وDNS."
            ),
            tool(
                "Burp Suite", "منصة اختبار تطبيقات الويب",
                "منصة لاختبار أمان تطبيقات الويب واعتراض طلبات HTTP وHTTPS.",
                "تحليل الطلبات والاستجابات واختبار التطبيقات المصرح بها.",
                "Windows وLinux وmacOS.",
                "نزّل نسخة Community أو Professional من PortSwigger.",
                "افتح التطبيق وتحقق من ظهور الواجهة الرئيسية.",
                "شغّل Burp Suite ثم افتح مشروعاً مؤقتاً.",
                "اربط متصفحاً بمختبر محلي واعترض طلباً تجريبياً.",
                "يعرض الطلب والاستجابة والرؤوس والبيانات.",
                "راجع إعداد البروكسي وشهادة CA واتصال المتصفح.",
                "تعلم HTTP وCookies وWeb Security Academy."
            )
        )
    ),

    TechDomain(
        "Software Engineering", "هندسة البرمجيات", "💻",
        "تصميم البرامج وبناؤها واختبارها وصيانتها.",
        listOf(
            tool(
                "Git", "نظام إدارة الإصدارات",
                "نظام موزع لتتبع تغييرات الملفات وإدارة نسخ المشاريع.",
                "حفظ تاريخ المشروع، الفروع، الدمج، والتعاون بين المطورين.",
                "Windows وLinux وmacOS، وAndroid عبر بيئات مثل Termux.",
                "Linux: sudo apt install git\nWindows: Git for Windows\nmacOS: brew install git",
                "git --version",
                "git init",
                "أنشئ مجلداً تجريبياً ثم نفّذ git init وأضف ملفاً واحفظ أول commit.",
                "تظهر حالة الملفات وسجل التعديلات والفروع.",
                "تحقق من إعداد الاسم والبريد وصلاحيات المجلد.",
                "تعلم add وcommit وbranch وmerge وremote."
            ),
            tool(
                "Gradle", "نظام بناء المشاريع",
                "أداة لأتمتة البناء وإدارة الاعتماديات وتشغيل مهام المشروع.",
                "بناء تطبيقات JVM وAndroid وإدارة المكتبات والاختبارات.",
                "Windows وLinux وmacOS.",
                "استخدم Gradle Wrapper الموجود في المشروع، أو ثبّت Gradle وفق النظام.",
                "./gradlew --version",
                "./gradlew tasks",
                "أنشئ مشروعاً تجريبياً وشغّل مهمة البناء.",
                "يعرض المهام ونتيجة البناء والأخطاء.",
                "راجع إصدار Java وإعدادات Wrapper والاتصال بالمستودعات.",
                "تعلم Gradle Kotlin DSL وإدارة الاعتماديات."
            ),
            tool(
                "Android Studio", "بيئة تطوير أندرويد",
                "بيئة تطوير رسمية لبناء تطبيقات Android واختبارها وتصحيحها.",
                "كتابة Kotlin وJava وCompose، وإدارة SDK والمحاكيات والبناء.",
                "Windows وLinux وmacOS؛ لا تتوفر بيئة IDE المكتبية الكاملة على Android.",
                "نزّل Android Studio من موقع Android Developers وثبّت Android SDK.",
                "افتح Android Studio وتحقق من SDK Manager.",
                "أنشئ مشروع Empty Activity وشغّله على محاكي أو جهاز.",
                "أنشئ شاشة بسيطة تحتوي نصاً وزراً واختبرها.",
                "تعرض نافذة Build سجل البناء، ويعرض Logcat سجلات التطبيق.",
                "راجع JDK وSDK وGradle ومكونات المحاكي.",
                "تعلم Kotlin وJetpack Compose ودورة حياة Android."
            )
        )
    ),

    TechDomain(
        "Mobile Computing", "الحوسبة المحمولة", "📱",
        "تطوير وفهم أنظمة الهواتف والتطبيقات والاتصال المحمول.",
        listOf(
            tool(
                "ADB", "جسر تصحيح أندرويد",
                "أداة سطر أوامر للتواصل مع أجهزة Android والمحاكيات.",
                "تثبيت التطبيقات، قراءة السجلات، تنفيذ أوامر الجهاز، وتصحيح الأخطاء.",
                "Windows وLinux وmacOS، ويحتاج Android إلى تفعيل خيارات المطور المناسبة.",
                "ثبّت Android SDK Platform Tools.",
                "adb version",
                "adb devices",
                "فعّل USB debugging ووصل جهاز اختبار ووافق على رسالة الثقة.",
                "يعرض قائمة الأجهزة المتصلة وحالة كل جهاز.",
                "راجع كابل USB وتعريفات الجهاز وتفويض التصحيح.",
                "تعلم adb install وadb logcat وadb shell."
            ),
            tool(
                "Android SDK", "حزمة تطوير أندرويد",
                "مجموعة أدوات ومكتبات لبناء تطبيقات Android.",
                "تجميع التطبيقات وإدارة المنصات وأدوات البناء والمحاكي.",
                "Windows وLinux وmacOS.",
                "ثبّت Android Studio أو Command-line Tools الرسمية.",
                "sdkmanager --list",
                "adb version",
                "أنشئ مشروعاً وحدد compileSdk وminSdk المناسبين.",
                "ابنِ تطبيقاً تجريبياً وتحقق من توافقه مع إصدار Android.",
                "راجع مسارات SDK وإصدارات الأدوات والاتصال.",
                "تعلم SDK Manager وBuild Tools وPlatform Tools."
            ),
            tool(
                "Kotlin", "لغة كوتلن",
                "لغة برمجة حديثة تعمل على JVM وتستخدم بكثرة في تطوير Android.",
                "تطوير التطبيقات والخدمات والبرامج متعددة المنصات.",
                "Windows وLinux وmacOS وبيئات JVM، مع خيارات على Android.",
                "ثبّت JDK ومترجم Kotlin أو استخدم بيئة تطوير مناسبة.",
                "kotlinc -version",
                "kotlinc hello.kt -include-runtime -d hello.jar",
                "اكتب برنامج Hello World ثم شغّله عبر Java.",
                "يعرض المترجم الأخطاء وينتج ملف JAR عند نجاح البناء.",
                "راجع إصدار JDK ومسار المترجم وإعدادات المشروع.",
                "تعلم الأنواع والدوال والكائنات وCoroutines."
            )
        )
    ),

    TechDomain(
        "Networking", "الشبكات", "🌐",
        "فهم وتصميم وإدارة الاتصال بين الأجهزة والخوادم.",
        listOf(
            tool(
                "Wireshark", "محلل حركة الشبكة",
                "أداة لتحليل الحزم والبروتوكولات.",
                "استكشاف الاتصال وتحليل البروتوكولات.",
                "Windows وLinux وmacOS.",
                "ثبّت Wireshark ومكتبة التقاط الحزم المناسبة.",
                "wireshark --version",
                "wireshark",
                "التقط اتصال DNS من مختبرك.",
                "يعرض الحزم وطبقات البروتوكول.",
                "راجع صلاحيات الالتقاط وواجهة الشبكة.",
                "تعلم TCP/IP وDNS ومرشحات العرض."
            ),
            tool(
                "Nmap", "استكشاف الشبكات",
                "أداة لاكتشاف الأجهزة والخدمات في الشبكات.",
                "جرد الشبكة وفحص المنافذ المصرح بها.",
                "Linux وWindows وmacOS.",
                "Linux: sudo apt install nmap",
                "nmap --version",
                "nmap 127.0.0.1",
                "افحص جهاز المختبر المحلي.",
                "يعرض المنافذ والخدمات المكتشفة.",
                "راجع صلاحيات الفحص واتصال الشبكة.",
                "تعلم TCP وUDP وDNS."
            ),
            tool(
                "iproute2", "أدوات إدارة الشبكة",
                "حزمة Linux لإدارة عناوين الشبكة والواجهات والمسارات.",
                "عرض الواجهات وعناوين IP وجداول التوجيه.",
                "Linux بشكل أساسي.",
                "Debian/Ubuntu: sudo apt install iproute2",
                "ip -Version",
                "ip address",
                "اعرض واجهات الشبكة في جهاز Linux تجريبي.",
                "يعرض الواجهات والعناوين وحالة الاتصال.",
                "تأكد من توفر الحزمة واستخدام الصلاحيات عند التعديل.",
                "تعلم ip link وip route وip neigh."
            )
        )
    ),

    TechDomain(
        "Systems Administration", "إدارة الأنظمة", "🖥",
        "إدارة الخوادم والمستخدمين والخدمات والموارد.",
        listOf(
            tool(
                "OpenSSH", "الاتصال الآمن",
                "مجموعة أدوات للاتصال البعيد المشفر وإدارة الخوادم.",
                "الدخول إلى الخوادم ونقل الملفات وإدارة المفاتيح.",
                "Linux وmacOS وWindows، مع عملاء SSH على أنظمة أخرى.",
                "Linux: sudo apt install openssh-client",
                "ssh -V",
                "ssh user@server",
                "اتصل بخادم مختبر تملكه أو لديك تصريح لإدارته.",
                "يعرض جلسة اتصال آمنة أو رسالة خطأ توضح سبب الفشل.",
                "راجع اسم المستخدم والعنوان والمنفذ والمفاتيح.",
                "تعلم مفاتيح SSH وSCP وإعدادات ssh_config."
            ),
            tool(
                "Ansible", "أتمتة إدارة الأنظمة",
                "أداة لأتمتة إعداد الخوادم وإدارة تكوينها.",
                "تثبيت الحزم وإدارة الخدمات وتنفيذ المهام على عدة أجهزة.",
                "Linux وmacOS؛ ويمكن التحكم بأجهزة Windows عبر طرق الاتصال المدعومة.",
                "python -m pip install --user ansible",
                "ansible --version",
                "ansible --help",
                "أنشئ inventory محلياً وشغّل مهمة ping على مختبرك.",
                "يعرض حالة نجاح المهمة أو فشلها لكل جهاز.",
                "راجع Python والاتصال وSSH وملف inventory.",
                "تعلم Playbooks وRoles وVariables."
            ),
            tool(
                "Docker", "منصة الحاويات",
                "منصة لتشغيل التطبيقات ضمن حاويات معزولة.",
                "تغليف التطبيقات وتشغيل الخدمات وتوحيد بيئات التطوير.",
                "Linux وWindows وmacOS؛ Android ليس منصة Docker Desktop المعتادة.",
                "ثبّت Docker Engine أو Docker Desktop حسب النظام.",
                "docker --version",
                "docker run hello-world",
                "شغّل الحاوية التجريبية الرسمية.",
                "يعرض Docker نتيجة تشغيل الحاوية.",
                "راجع خدمة Docker والصلاحيات والاتصال بالمستودع.",
                "تعلم Images وContainers وVolumes وCompose."
            )
        )
    ),

    TechDomain(
        "Cloud Computing", "الحوسبة السحابية", "☁",
        "تشغيل وإدارة البنية التحتية والخدمات عبر منصات سحابية.",
        listOf(
            tool(
                "AWS CLI", "واجهة أوامر AWS",
                "أداة لإدارة خدمات Amazon Web Services من الطرفية.",
                "إدارة الموارد السحابية ومراقبتها وأتمتة المهام.",
                "Windows وLinux وmacOS.",
                "ثبّت AWS CLI v2 وفق تعليمات النظام الرسمية.",
                "aws --version",
                "aws help",
                "استخدم حساباً تجريبياً واضبط بيانات اعتماد محدودة الصلاحيات.",
                "تعرض الأداة معلومات الخدمة ونتائج الأوامر.",
                "راجع المنطقة وبيانات الاعتماد والصلاحيات.",
                "تعلم IAM وEC2 وS3 ومبدأ أقل صلاحية."
            ),
            tool(
                "Terraform", "إدارة البنية التحتية",
                "أداة Infrastructure as Code لتعريف الموارد وإدارتها.",
                "إنشاء البنية السحابية وتعديلها وتوثيقها.",
                "Windows وLinux وmacOS.",
                "ثبّت Terraform من HashiCorp.",
                "terraform version",
                "terraform init",
                "ابدأ بمشروع محلي واستخدم terraform validate.",
                "يعرض خطة التغييرات قبل تطبيقها.",
                "راجع إعدادات Provider وملفات المشروع.",
                "تعلم Providers وResources وState."
            ),
            tool(
                "kubectl", "إدارة Kubernetes",
                "أداة سطر أوامر للتعامل مع مجموعات Kubernetes.",
                "إدارة Pods وDeployments وServices.",
                "Windows وLinux وmacOS.",
                "ثبّت kubectl المطابق لإصدار المجموعة.",
                "kubectl version --client",
                "kubectl help",
                "اتصل بمجموعة اختبار محلية قبل إدارة أي مجموعة حقيقية.",
                "يعرض موارد المجموعة وحالتها.",
                "راجع kubeconfig والاتصال وصلاحيات RBAC.",
                "تعلم Pods وDeployments وServices."
            )
        )
    ),

    TechDomain(
        "Database Engineering", "هندسة قواعد البيانات", "🗄",
        "تصميم قواعد البيانات وتخزين البيانات والاستعلام عنها وتحسينها.",
        listOf(
            tool(
                "SQLite", "قاعدة بيانات مدمجة",
                "محرك قواعد بيانات علائقي خفيف يعمل دون خادم منفصل.",
                "تخزين بيانات التطبيقات والبرامج المحلية.",
                "Windows وLinux وmacOS وAndroid وأنظمة أخرى.",
                "Linux: sudo apt install sqlite3",
                "sqlite3 --version",
                "sqlite3 test.db",
                "أنشئ جدولاً تجريبياً وأضف سجلاً ثم استعلم عنه.",
                "يعرض نتائج SQL ورسائل التنفيذ.",
                "راجع مسار قاعدة البيانات وصلاحيات الكتابة.",
                "تعلم SQL والفهارس والمعاملات."
            ),
            tool(
                "PostgreSQL", "قاعدة بيانات علائقية",
                "نظام قواعد بيانات مفتوح المصدر ومتقدم.",
                "تخزين البيانات وإدارة المعاملات والاستعلامات المعقدة.",
                "Linux وWindows وmacOS.",
                "ثبّت PostgreSQL Server وعميل psql.",
                "psql --version",
                "psql -U postgres",
                "أنشئ قاعدة بيانات وجدولاً في بيئة اختبار.",
                "يعرض psql نتائج الاستعلامات وحالة الاتصال.",
                "راجع الخدمة والمنفذ والمستخدم وكلمة المرور.",
                "تعلم SQL والفهارس والنسخ الاحتياطي."
            ),
            tool(
                "Redis", "مخزن بيانات سريع",
                "مخزن بيانات يعمل في الذاكرة ويدعم هياكل بيانات متعددة.",
                "التخزين المؤقت والطوابير والجلسات.",
                "Linux وmacOS وWindows عبر خيارات مدعومة أو WSL.",
                "ثبّت Redis وفق النظام أو استخدم حاوية رسمية.",
                "redis-server --version",
                "redis-cli ping",
                "شغّل الخدمة واختبر اتصال العميل.",
                "الرد PONG يؤكد استجابة الخادم.",
                "راجع عنوان الخادم والمنفذ وحالة الخدمة.",
                "تعلم Strings وHashes وLists وPersistence."
            )
        )
    ),

    TechDomain(
        "Artificial Intelligence", "الذكاء الاصطناعي", "🧠",
        "بناء الأنظمة الذكية وتدريب النماذج وتحليل البيانات.",
        listOf(
            tool(
                "Python", "لغة بايثون",
                "لغة برمجة عالية المستوى واسعة الاستخدام في الذكاء الاصطناعي.",
                "تحليل البيانات وتطوير النماذج والأتمتة.",
                "Windows وLinux وmacOS وAndroid عبر بيئات مناسبة.",
                "ثبّت Python من المصدر الرسمي أو مدير حزم النظام.",
                "python --version",
                "python",
                "اكتب برنامجاً يقرأ قائمة أرقام ويحسب المتوسط.",
                "يعرض مخرجات البرنامج أو أخطاء التنفيذ.",
                "راجع إصدار Python والبيئة الافتراضية والحزم.",
                "تعلم NumPy وPandas ثم أساسيات تعلم الآلة."
            ),
            tool(
                "PyTorch", "إطار تعلم عميق",
                "إطار عمل لبناء وتدريب الشبكات العصبية.",
                "التعلم العميق والرؤية الحاسوبية ومعالجة اللغة.",
                "Linux وWindows وmacOS مع اختلاف دعم GPU.",
                "ثبّت الإصدار المناسب من تعليمات PyTorch الرسمية.",
                "python -c \"import torch; print(torch.__version__)\"",
                "python -c \"import torch; print(torch.tensor([1,2,3]))\"",
                "أنشئ Tensor ثم نفّذ عملية حسابية بسيطة.",
                "يعرض الإصدار ونتيجة العملية الحسابية.",
                "راجع توافق Python وCUDA وتعريفات GPU.",
                "تعلم Tensors وAutograd وNeural Networks."
            ),
            tool(
                "Jupyter", "دفاتر تفاعلية",
                "بيئة تفاعلية لكتابة الشيفرات والشرح والرسوم داخل دفاتر.",
                "التجارب وتحليل البيانات والتعليم.",
                "Windows وLinux وmacOS وبيئات خوادم.",
                "python -m pip install jupyterlab",
                "jupyter --version",
                "jupyter lab",
                "أنشئ Notebook ونفّذ خلية Python.",
                "تظهر النتائج أسفل الخلايا.",
                "راجع البيئة الافتراضية والمنفذ والمتصفح.",
                "تعلم Markdown وVisualization وتحليل البيانات."
            )
        )
    ),

    TechDomain(
        "Hardware Engineering", "هندسة الأجهزة والعتاد", "🔧",
        "تصميم الدارات الإلكترونية وفهم مكونات الحاسوب والأجهزة.",
        listOf(
            tool(
                "KiCad", "تصميم الدارات",
                "حزمة مفتوحة المصدر لتصميم الدارات المطبوعة PCB.",
                "رسم المخططات وتصميم لوحات الدارات وإخراج ملفات التصنيع.",
                "Windows وLinux وmacOS.",
                "نزّل KiCad من الموقع الرسمي أو مدير الحزم.",
                "تحقق من رقم الإصدار من نافذة About.",
                "افتح مشروعاً جديداً وأنشئ مخططاً.",
                "أضف مقاومة ومصدراً ومكوناً تجريبياً إلى المخطط.",
                "يعرض المخطط وقواعد التوصيل ونتائج فحص التصميم.",
                "راجع المكتبات والرموز وتطابق Footprints.",
                "تعلم ERC وPCB Layout وDRC."
            ),
            tool(
                "LTspice", "محاكي الدارات",
                "أداة لمحاكاة الدارات الإلكترونية وتحليل سلوكها.",
                "تحليل الجهد والتيار والاستجابة الزمنية والترددية.",
                "Windows وmacOS؛ دعم Linux قد يحتاج حلول توافق.",
                "ثبّت النسخة الرسمية المناسبة لنظامك.",
                "افتح البرنامج وتحقق من معلومات الإصدار.",
                "أنشئ مخطط دائرة RC وشغّل المحاكاة.",
                "غيّر قيمة المقاومة ولاحظ تأثيرها على الاستجابة.",
                "يعرض موجات الجهد والتيار والنتائج.",
                "راجع نماذج المكونات وإعدادات التحليل.",
                "تعلم Transient وAC وDC Sweep."
            ),
            tool(
                "Arduino IDE", "بيئة أردوينو",
                "بيئة لكتابة ورفع البرامج إلى لوحات Arduino.",
                "برمجة المتحكمات والنماذج الإلكترونية.",
                "Windows وLinux وmacOS.",
                "ثبّت Arduino IDE وأضف تعريف اللوحة عند الحاجة.",
                "تحقق من إصدار IDE ومن ظهور اللوحة.",
                "افتح مثال Blink واختر اللوحة والمنفذ.",
                "ارفع المثال إلى لوحة تملكها.",
                "يظهر سجل الرفع ويمكن ملاحظة عمل LED.",
                "راجع الكابل والمنفذ وتعريف USB واللوحة المحددة.",
                "تعلم GPIO وSerial وLibraries."
            )
        )
    ),

    TechDomain(
        "Embedded Systems & IoT", "الأنظمة المضمنة وإنترنت الأشياء", "📡",
        "برمجة المتحكمات وربط الأجهزة والأنظمة بالعالم الرقمي.",
        listOf(
            tool(
                "PlatformIO", "منصة تطوير الأنظمة المضمنة",
                "بيئة تطوير لإدارة مشاريع المتحكمات والمكتبات والبناء.",
                "بناء البرامج ورفعها وتصحيحها على لوحات متعددة.",
                "Windows وLinux وmacOS.",
                "ثبّت إضافة PlatformIO في Visual Studio Code.",
                "تحقق من ظهور PlatformIO Home.",
                "أنشئ مشروعاً واختر نوع اللوحة.",
                "ابنِ مثال Blink على لوحة مدعومة.",
                "يعرض سجل البناء والرفع.",
                "راجع تعريف اللوحة والمنفذ والمكتبات.",
                "تعلم platformio.ini وSerial Monitor."
            ),
            tool(
                "ESP-IDF", "إطار تطوير ESP32",
                "إطار التطوير الرسمي من Espressif لعائلة ESP32.",
                "تطوير البرامج والاتصال اللاسلكي وإدارة مكونات الشريحة.",
                "Linux وWindows وmacOS.",
                "اتبع دليل التثبيت الرسمي وثبّت الأدوات المطابقة.",
                "idf.py --version",
                "idf.py build",
                "ابدأ بمثال Hello World على لوحة اختبار.",
                "يعرض البناء الملفات والأخطاء.",
                "راجع إعدادات الهدف وسلسلة الأدوات والمنفذ.",
                "تعلم FreeRTOS وWi-Fi وGPIO."
            ),
            tool(
                "Mosquitto", "وسيط MQTT",
                "وسيط رسائل MQTT لربط أجهزة إنترنت الأشياء.",
                "تبادل الرسائل بين الأجهزة والخدمات.",
                "Linux وWindows وmacOS.",
                "ثبّت Mosquitto والعميل المناسب لنظامك.",
                "mosquitto -h",
                "mosquitto_sub -h localhost -t test",
                "افتح طرفية ثانية وانشر رسالة إلى الموضوع test.",
                "يستقبل المشترك الرسالة المنشورة.",
                "راجع عنوان الوسيط والمنفذ وإعدادات المصادقة.",
                "تعلم Topics وQoS وRetained Messages."
            )
        )
    ),

    TechDomain(
        "Digital Forensics", "التحليل الجنائي الرقمي", "🔍",
        "جمع الأدلة الرقمية وحفظها وتحليلها بطريقة قابلة للتحقق.",
        listOf(
            tool(
                "Autopsy", "منصة تحليل جنائي",
                "واجهة تحليل جنائي رقمي مبنية على أدوات Sleuth Kit.",
                "فحص صور الأقراص وتحليل الملفات والبيانات الوصفية.",
                "Windows وLinux.",
                "ثبّت Autopsy وفق الحزمة الرسمية ومتطلباتها.",
                "افتح البرنامج وتحقق من رقم الإصدار.",
                "أنشئ Case تجريبية وأضف صورة قرص اختبار.",
                "حلل صورة تدريبية تملك حق فحصها.",
                "يعرض الملفات والبيانات المستخرجة ونتائج التحليل.",
                "راجع سلامة الصورة ومساحة التخزين وإعدادات الوحدات.",
                "تعلم حفظ الأدلة والتوثيق وسلاسل الحيازة."
            ),
            tool(
                "Volatility", "تحليل ذاكرة RAM",
                "إطار عمل لتحليل تفريغات الذاكرة الرقمية.",
                "تحليل العمليات والوحدات والاتصالات ضمن أدلة الذاكرة.",
                "Linux وWindows وmacOS بحسب إصدار الأداة.",
                "ثبّت Volatility 3 وفق تعليمات المشروع.",
                "vol -h",
                "vol -f memory.raw windows.info",
                "استخدم ملف ذاكرة تدريبي موثقاً ومخصصاً للتعلم.",
                "يعرض معلومات النظام والنتائج المتاحة من التفريغ.",
                "راجع نوع التفريغ والإضافات وتوافق إصدار الأداة.",
                "تعلم بنية الذاكرة وتحليل العمليات."
            ),
            tool(
                "Sleuth Kit", "مجموعة أدوات الأدلة الرقمية",
                "مجموعة أدوات لتحليل أنظمة الملفات وصور الأقراص.",
                "فحص الأقسام والملفات والبيانات الوصفية.",
                "Linux وWindows وmacOS.",
                "ثبّت The Sleuth Kit من الحزم الرسمية.",
                "fls -V",
                "mmls disk-image.dd",
                "استخدم صورة قرص تدريبية للقراءة فقط.",
                "يعرض جداول الأقسام ومعلومات نظام الملفات.",
                "راجع نوع الصورة وحجمها وصلاحيات القراءة.",
                "تعلم fls وicat وfsstat."
            )
        )
    ),

    TechDomain(
        "Data Engineering", "هندسة البيانات", "📊",
        "جمع البيانات ونقلها وتنظيفها وتحويلها وبناء خطوط المعالجة.",
        listOf(
            tool(
                "Pandas", "تحليل البيانات",
                "مكتبة Python لمعالجة البيانات الجدولية وتحليلها.",
                "قراءة الملفات وتنظيف البيانات وتحويلها وتلخيصها.",
                "Windows وLinux وmacOS وبيئات Python.",
                "python -m pip install pandas",
                "python -c \"import pandas as pd; print(pd.__version__)\"",
                "python -c \"import pandas as pd; print(pd.DataFrame({'x':[1,2]}))\"",
                "أنشئ جدولاً صغيراً واحسب متوسط أحد الأعمدة.",
                "يعرض DataFrame ونتيجة العمليات.",
                "راجع إصدار Python والبيئة والحزم.",
                "تعلم القراءة والدمج والتجميع والتنظيف."
            ),
            tool(
                "Apache Spark", "معالجة البيانات الموزعة",
                "محرك لمعالجة البيانات الكبيرة على أجهزة متعددة أو جهاز واحد.",
                "تحويل البيانات والاستعلامات والمعالجة الموزعة.",
                "Linux وWindows وmacOS مع متطلبات Java أو Python حسب الاستخدام.",
                "ثبّت Java ومتطلبات Spark ثم اتبع دليل التثبيت.",
                "spark-submit --version",
                "pyspark",
                "نفّذ عملية تجميع بسيطة على مجموعة بيانات صغيرة.",
                "يعرض Spark خطة التنفيذ والنتائج.",
                "راجع Java وPython وتهيئة البيئة.",
                "تعلم DataFrames وSpark SQL وPartitions."
            ),
            tool(
                "Apache Airflow", "إدارة خطوط البيانات",
                "منصة لجدولة وإدارة سير مهام البيانات.",
                "تنسيق المهام والاعتماديات ومراقبة تنفيذ خطوط العمل.",
                "Linux وبيئات تشغيل مدعومة؛ Windows غالباً عبر WSL أو حاويات.",
                "اتبع دليل التثبيت الرسمي واستخدم قيود الإصدارات المناسبة.",
                "airflow version",
                "airflow info",
                "أنشئ DAG تدريبياً بسيطاً وشغّله في بيئة محلية.",
                "تعرض الواجهة حالات المهام وسجل التنفيذ.",
                "راجع إصدار Python وقاعدة البيانات وإعدادات Airflow.",
                "تعلم DAGs وOperators وScheduling."
            )
        )
    )
)

private enum class HomePage {
    HOME, DOMAIN, TOOL, ENVIRONMENT
}

@Composable
fun HomeScreen() {
    var page by remember { mutableStateOf(HomePage.HOME) }
    var selectedDomain by remember { mutableStateOf<TechDomain?>(null) }
    var selectedTool by remember { mutableStateOf<TechTool?>(null) }
    var selectedEnvironment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SyrianoNavy)
    ) {
        when (page) {
            HomePage.HOME -> HomeContent(
                onEnvironment = {
                    selectedEnvironment = it
                    page = HomePage.ENVIRONMENT
                },
                onDomain = {
                    selectedDomain = it
                    page = HomePage.DOMAIN
                }
            )

            HomePage.DOMAIN -> selectedDomain?.let { domain ->
                DomainContent(
                    domain = domain,
                    onBack = { page = HomePage.HOME },
                    onTool = {
                        selectedTool = it
                        page = HomePage.TOOL
                    }
                )
            }

            HomePage.TOOL -> selectedTool?.let { selected ->
                ToolContent(
                    tool = selected,
                    onBack = { page = HomePage.DOMAIN },
                    onEnvironment = {
                        selectedEnvironment = it
                        page = HomePage.ENVIRONMENT
                    }
                )
            }

            HomePage.ENVIRONMENT -> EnvironmentContent(
                environment = selectedEnvironment,
                onBack = {
                    page = when {
                        selectedTool != null -> HomePage.TOOL
                        selectedDomain != null -> HomePage.DOMAIN
                        else -> HomePage.HOME
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeContent(
    onEnvironment: (String) -> Unit,
    onDomain: (TechDomain) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "SYRIANO",
                        color = SyrianoWhite,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "بوابتك إلى العالم التقني",
                        color = SyrianoSilver,
                        fontSize = 13.sp
                    )
                }
                Text("SYR", color = SyrianoCyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Text(
                "بيئات التشغيل",
                color = SyrianoWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EnvironmentCard(
                    name = "Linux",
                    arabic = "بيئة لينكس",
                    symbol = "⌘",
                    color = SyrianoGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onEnvironment("Linux") }
                )
                EnvironmentCard(
                    name = "Termux",
                    arabic = "طرفية أندرويد",
                    symbol = ">_",
                    color = SyrianoCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onEnvironment("Termux") }
                )
            }
        }

        item {
            Text(
                "المجالات التقنية",
                color = SyrianoWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(techDomains) { domain ->
            DomainCard(domain = domain, onClick = { onDomain(domain) })
        }

        item {
            Spacer(Modifier.height(12.dp))
            Text(
                "SYRIANO • TECHNICAL KNOWLEDGE",
                color = SyrianoSilver,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EnvironmentCard(
    name: String,
    arabic: String,
    symbol: String,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SyrianoCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(symbol, color = color, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text(name, color = SyrianoWhite, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(arabic, color = SyrianoSilver, fontSize = 12.sp)
            Text("فتح البيئة", color = color, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DomainCard(
    domain: TechDomain,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = SyrianoCard)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(domain.symbol, fontSize = 25.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    domain.name,
                    color = SyrianoWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(domain.arabic, color = SyrianoSilver, fontSize = 12.sp)
            }
            Text("‹", color = SyrianoCyan, fontSize = 27.sp)
        }
    }
}

@Composable
private fun PageHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) {
            Text("‹  رجوع", color = SyrianoCyan)
        }
        Text(
            title,
            color = SyrianoWhite,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )
        Text(subtitle, color = SyrianoSilver, fontSize = 13.sp)
    }
}

@Composable
private fun DomainContent(
    domain: TechDomain,
    onBack: () -> Unit,
    onTool: (TechTool) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageHeader(
                title = domain.name,
                subtitle = domain.arabic,
                onBack = onBack
            )
        }

        item {
            InfoCard("عن المجال", domain.description)
        }

        item {
            Text(
                "أدوات المجال",
                color = SyrianoWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(domain.tools) { tool ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTool(tool) },
                colors = CardDefaults.cardColors(containerColor = SyrianoCard),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tool.name, color = SyrianoCyan, fontWeight = FontWeight.Bold)
                        Text(tool.arabic, color = SyrianoSilver, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tool.purpose,
                            color = SyrianoWhite,
                            fontSize = 12.sp
                        )
                    }
                    Text("‹", color = SyrianoCyan, fontSize = 26.sp)
                }
            }
        }
    }
}

@Composable
private fun ToolContent(
    tool: TechTool,
    onBack: () -> Unit,
    onEnvironment: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PageHeader(
                title = tool.name,
                subtitle = tool.arabic,
                onBack = onBack
            )

            InfoCard("1. التعريف", tool.purpose)
            InfoCard("2. الاستخدامات", tool.uses)
            InfoCard("3. أنظمة التشغيل المدعومة", tool.platforms)
            InfoCard("4. التثبيت", tool.install)
            InfoCard("5. التحقق من التثبيت", tool.verify)
            InfoCard("6. التشغيل الأول", tool.run)
            InfoCard("7. التطبيق العملي", tool.practice)
            InfoCard("8. قراءة النتائج", tool.results)
            InfoCard("9. حل المشاكل الشائعة", tool.problems)
            InfoCard("10. الخطوات التالية", tool.next)

            Text(
                "التشغيل الفعلي سيُفعّل بعد ربط بيئة التشغيل المناسبة.",
                color = SyrianoOrange,
                fontSize = 12.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SyrianoCard)
                .padding(12.dp)
        ) {
            Text(
                "اختر بيئة التشغيل المناسبة",
                color = SyrianoWhite,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onEnvironment("Linux") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SyrianoGreen
                    )
                ) {
                    Text("Linux", color = SyrianoNavy)
                }
                Button(
                    onClick = { onEnvironment("Termux") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SyrianoCyan
                    )
                ) {
                    Text("Termux", color = SyrianoNavy)
                }
            }
        }
    }
}

@Composable
private fun EnvironmentContent(
    environment: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(
            title = environment,
            subtitle = if (environment == "Linux") {
                "بيئة تشغيل Linux"
            } else {
                "بيئة تشغيل Termux"
            },
            onBack = onBack
        )

        InfoCard(
            "حالة البيئة",
            "الواجهة جاهزة لاستقبال تكامل البيئة. لم يتم ربط محرك التشغيل الحقيقي بعد."
        )

        InfoCard(
            "ما الذي سيصبح متاحاً بعد الربط؟",
            "• طرفية تفاعلية حقيقية.\n" +
            "• تنفيذ الأوامر داخل البيئة المحددة.\n" +
            "• عرض المخرجات والأخطاء الفعلية.\n" +
            "• إدارة الحزم والأدوات المتوافقة.\n" +
            "• حفظ سجل الجلسات وفق إعدادات المستخدم."
        )

        InfoCard(
            "ملاحظة تقنية",
            if (environment == "Linux") {
                "سيتم تحديد طريقة تشغيل Linux ومتطلباتها وحدودها قبل تفعيل الطرفية. وجود واجهة طرفية وحده لا يعني وجود نظام Linux فعلي."
            } else {
                "سيتم ربط التطبيق مع Termux وفق واجهات التكامل والصلاحيات المتاحة. لن ندّعي أن الطرفية تعمل قبل اختبار التنفيذ الحقيقي."
            }
        )

        Text(
            "هذه صفحة تجهيز وربط، وليست طرفية تشغيل حالية.",
            color = SyrianoOrange,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun InfoCard(
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = SyrianoCard)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                color = SyrianoCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                body,
                color = SyrianoWhite,
                fontSize = 13.sp,
                lineHeight = 21.sp
            )
        }
    }
}
