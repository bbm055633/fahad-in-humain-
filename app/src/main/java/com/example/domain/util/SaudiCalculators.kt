package com.example.domain.util

/**
 * حاسبات الزكاة وضريبة القيمة المضافة ZATCA والأنظمة السعودية
 */
object SaudiCalculators {

    /**
     * حساب الزكاة الشرعية: 2.5% من صافي الثروة النقدية الحولية
     */
    fun calculateZakat(netWealth: Double): Double {
        if (netWealth <= 0) return 0.0
        return netWealth * 0.025
    }

    /**
     * حساب ضريبة القيمة المضافة ZATCA (15%)
     */
    data class VatResult(
        val baseAmount: Double,
        val vatAmount: Double,
        val totalWithVat: Double
    )

    fun calculateVat(amount: Double, isAlreadyInclusive: Boolean = false): VatResult {
        if (amount <= 0) return VatResult(0.0, 0.0, 0.0)
        return if (isAlreadyInclusive) {
            val base = amount / 1.15
            val vat = amount - base
            VatResult(base, vat, amount)
        } else {
            val vat = amount * 0.15
            val total = amount + vat
            VatResult(amount, vat, total)
        }
    }

    /**
     * نماذج مستندات نظام العمل السعودي
     */
    fun generateLaborContractSummary(
        employeeName: String,
        companyName: String,
        jobTitle: String,
        salarySar: Double,
        contractDurationMonths: Int
    ): String {
        return """
            عقد عمل موحد وفق نظام العمل السعودي (منصة قوى / وزارة الموارد البشرية)
            --------------------------------------------------------
            الطرف الأول (صاحب العمل): $companyName
            الطرف الثاني (الموظف): $employeeName
            المسمى الوظيفي: $jobTitle
            الأجر الشهري الأساسي: $salarySar ريال سعودي
            مدة العقد: ${if (contractDurationMonths > 0) "$contractDurationMonths شهراً (محدد المدة)" else "غير محدد المدة"}
            فترة التجربة: 90 يوماً قابلة للتمديد لـ 180 يوماً بالاتفاق.
            الإجازة السنوية: 30 يوماً مدفوعة الأجر سنوياً.
            يخضع هذا العقد لكافة أحكام نظام العمل ولائحته التنفيذية بالمملكة العربية السعودية.
        """.trimIndent()
    }
}
