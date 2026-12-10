package com.example.domain

import com.example.data.local.SavedVehicleEntity

enum class CodeSeverity(val label: String) {
  LOW("Low • Monitor"),
  MODERATE("Moderate • Inspect Soon"),
  HIGH("High • Service Promptly"),
}

data class ObdDiagnosis(
  val code: String,
  val title: String,
  val systemAffected: String,
  val severity: CodeSeverity,
  val summary: String,
  val otherPossibleCauses: List<String>,
  val primaryPart: PartWithDetails?,
  val secondaryParts: List<PartWithDetails>,
  val isExactCodeMatch: Boolean,
)

object RepairBuddyEngine {

  const val DISCLAIMER_TEXT = LegalDisclaimers.REPAIR_BUDDY_DIAGNOSTIC

  private data class ObdRule(
    val codePattern: Regex,
    val title: String,
    val systemAffected: String,
    val severity: CodeSeverity,
    val summary: String,
    val otherCauses: List<String>,
    val preferredPartIds: List<String>,
    val fallbackCategories: List<String>,
  )

  private val rules =
    listOf(
      ObdRule(
        codePattern = Regex("^P030[1-8]$"),
        title = "Single-Cylinder Misfire Detected",
        systemAffected = "Ignition & Combustion System",
        severity = CodeSeverity.HIGH,
        summary =
          "The engine computer detected repeated misfires on a specific cylinder. A failing ignition coil-on-plug or fouled spark plug is the most frequent single-part fix.",
        otherCauses =
          listOf(
            "Faulty fuel injector or clogged fuel rail",
            "Low cylinder compression or valve issue",
            "Damaged coil harness connector or vacuum leak",
          ),
        preferredPartIds = listOf("part_denso_ignition_coil", "part_ngk_iridium_plugs"),
        fallbackCategories = listOf("Ignition"),
      ),
      ObdRule(
        codePattern = Regex("^P0300$"),
        title = "Random / Multiple Cylinder Misfire Detected",
        systemAffected = "Ignition & Fuel Delivery System",
        severity = CodeSeverity.HIGH,
        summary =
          "Multiple cylinders are misfiring intermittently. Worn spark plugs are the most common first replacement, followed by weak ignition coils.",
        otherCauses =
          listOf(
            "Intake manifold vacuum leak or MAF sensor drift",
            "Low fuel rail pressure or weak fuel pump",
            "Timing chain stretch or carbon buildup",
          ),
        preferredPartIds = listOf("part_ngk_iridium_plugs", "part_denso_ignition_coil"),
        fallbackCategories = listOf("Ignition", "Engine & Filters"),
      ),
      ObdRule(
        codePattern = Regex("^P017[14]$|^P010[0-3]$"),
        title = "System Too Lean / Airflow Metering Fault",
        systemAffected = "Air Intake & Fuel Trim System",
        severity = CodeSeverity.MODERATE,
        summary =
          "Unmetered air or restricted airflow is disrupting the air-fuel ratio. Inspecting and replacing a contaminated engine air filter and worn spark plugs often resolves lean/airflow codes.",
        otherCauses =
          listOf(
            "Cracked intake boot or PCV vacuum hose leak",
            "Failing Mass Airflow (MAF) or upstream O2 sensor",
            "Weak fuel delivery pressure",
          ),
        preferredPartIds = listOf("part_kn_air_filter", "part_ngk_iridium_plugs"),
        fallbackCategories = listOf("Engine & Filters", "Ignition"),
      ),
      ObdRule(
        codePattern = Regex("^P056[0-3]$|^U0100$|^U01[0-9]{2}$"),
        title = "System Voltage Low / Module Communication Drop",
        systemAffected = "Charging & Electrical Power System",
        severity = CodeSeverity.HIGH,
        summary =
          "Control modules lost stable reference voltage or dropped off the CAN bus. A weak or sulfated 12V battery is the #1 culprit behind false U-codes and low-voltage alerts.",
        otherCauses =
          listOf(
            "Failing alternator or loose serpentine belt",
            "Corroded battery terminals or chassis ground strap",
            "Damaged CAN bus wiring harness",
          ),
        preferredPartIds = listOf("part_optima_yellowtop", "part_noco_gb40_booster"),
        fallbackCategories = listOf("Electrical"),
      ),
      ObdRule(
        codePattern = Regex("^P052[0-4]$"),
        title = "Engine Oil Pressure Sensor / Low Flow Alert",
        systemAffected = "Engine Lubrication System",
        severity = CodeSeverity.HIGH,
        summary =
          "Oil pressure dipped below spec or fluctuated at startup. A clogged or collapsed oil filter bypass valve is a common maintenance-related cause.",
        otherCauses =
          listOf(
            "Failed oil pressure sending unit switch",
            "Critically low oil level or degraded oil viscosity",
            "Worn oil pump or internal bearing clearance",
          ),
        preferredPartIds = listOf("part_mobil1_oil_filter", "part_wix_xp_filter"),
        fallbackCategories = listOf("Engine & Filters"),
      ),
      ObdRule(
        codePattern = Regex("^P0420$|^P0430$"),
        title = "Catalyst System Efficiency Below Threshold",
        systemAffected = "Ignition & Emissions Control",
        severity = CodeSeverity.MODERATE,
        summary =
          "The catalytic converter is struggling to clean exhaust gases. Incomplete combustion from aging spark plugs or weak coils frequently triggers or worsens P0420/P0430.",
        otherCauses =
          listOf(
            "Exhaust manifold leak before downstream O2 sensor",
            "Faulty downstream oxygen sensor",
            "Internally degraded catalytic converter core",
          ),
        preferredPartIds = listOf("part_ngk_iridium_plugs", "part_denso_ignition_coil"),
        fallbackCategories = listOf("Ignition", "Engine & Filters"),
      ),
      ObdRule(
        codePattern = Regex("^C00[3-5][0-9]$|^C12[0-9]{2}$|^C0265$"),
        title = "Wheel Speed / Braking Control Fault",
        systemAffected = "Braking & ABS Chassis System",
        severity = CodeSeverity.HIGH,
        summary =
          "Abnormal wheel deceleration or brake pulsation was logged by the ABS/ESC module. Worn brake pads, heat-warped rotors, or metallic debris on the hub ring commonly contribute.",
        otherCauses =
          listOf(
            "Damaged ABS wheel speed sensor or tone ring",
            "Frayed wheel-well sensor wiring harness",
            "ABS hydraulic modulator or wheel bearing play",
          ),
        preferredPartIds =
          listOf(
            "part_akebono_pads_camry",
            "part_powerstop_z23_kit",
            "part_brembo_rotor_f150",
            "part_bosch_quietcast_pads",
          ),
        fallbackCategories = listOf("Brakes"),
      ),
      ObdRule(
        codePattern = Regex("^C1[3-9][0-9]{2}$|^C05[0-9]{2}$"),
        title = "Suspension Damper / Ride Height Control Fault",
        systemAffected = "Suspension & Steering Chassis",
        severity = CodeSeverity.MODERATE,
        summary =
          "Excessive body roll, damper rebound, or stabilizer play was detected. Worn strut assemblies and loose sway bar end links are the most common wear items.",
        otherCauses =
          listOf(
            "Bent control arm or worn ball joint bushing",
            "Faulty ride-height level sensor",
            "Alignment out of specification",
          ),
        preferredPartIds =
          listOf("part_bilstein_b6_struts", "part_kyb_excelg_strut", "part_moog_swaybar_link"),
        fallbackCategories = listOf("Suspension"),
      ),
      ObdRule(
        codePattern = Regex("^B[0-9]{4}$"),
        title = "Body / Exterior Lighting Circuit Fault",
        systemAffected = "Body Lighting & Electrical",
        severity = CodeSeverity.LOW,
        summary =
          "Body Control Module (BCM) detected an open or high-resistance circuit in exterior lighting or cabin accessories. Replacing failing headlight bulbs is the most common fix.",
        otherCauses =
          listOf(
            "Blown fuse, relay, or corroded bulb socket",
            "Damaged headlight wiring pigtail",
            "Faulty BCM driver output",
          ),
        preferredPartIds = listOf("part_philips_led_headlight", "part_optima_yellowtop"),
        fallbackCategories = listOf("Lighting", "Electrical"),
      ),
    )

  val quickSampleCodes: List<Pair<String, String>> =
    listOf(
      "P0304" to "Cylinder 4 Misfire",
      "P0300" to "Random Misfire",
      "P0171" to "System Too Lean",
      "P0562" to "Low System Voltage",
      "P0524" to "Low Oil Pressure",
      "C0035" to "Brake / Wheel Speed",
      "C1400" to "Suspension Control",
      "B2500" to "Headlight Circuit",
    )

  fun isValidObdFormat(rawCode: String): Boolean {
    val clean = rawCode.trim().uppercase()
    return Regex("^[PCBU][0-9A-F]{4}$").matches(clean)
  }

  fun diagnose(
    rawCode: String,
    catalogParts: List<PartWithDetails>,
    activeVehicle: SavedVehicleEntity?,
  ): ObdDiagnosis? {
    val cleanCode = rawCode.trim().uppercase()
    if (cleanCode.isBlank()) return null

    val matchedRule = rules.firstOrNull { it.codePattern.matches(cleanCode) }

    val (title, system, severity, summary, otherCauses, preferredIds, fallbackCats, isExact) =
      if (matchedRule != null) {
        RuleOutput(
          matchedRule.title,
          matchedRule.systemAffected,
          matchedRule.severity,
          matchedRule.summary,
          matchedRule.otherCauses,
          matchedRule.preferredPartIds,
          matchedRule.fallbackCategories,
          true,
        )
      } else {
        fallbackByPrefix(cleanCode)
      }

    // Prioritize parts strictly compatible with active garage vehicle first, then universal, then highest matchScore
    val candidatePool =
      catalogParts.filter { item ->
        item.part.id in preferredIds || item.part.category in fallbackCats
      }

    val strictlyFilteredPool =
      if (activeVehicle != null) {
        val exactOnly =
          candidatePool.filter { it.compatibilityStatus == CompatibilityStatus.EXACT_FIT }
        if (exactOnly.isNotEmpty()) exactOnly
        else candidatePool.filter { it.compatibilityStatus == CompatibilityStatus.UNIVERSAL_FIT }
      } else {
        candidatePool
      }

    val sortedCandidates =
      strictlyFilteredPool.sortedWith(
        compareBy<PartWithDetails> {
            val idx = preferredIds.indexOf(it.part.id)
            if (idx >= 0) idx else Int.MAX_VALUE
          }
          .thenByDescending { it.matchScore }
      )

    return ObdDiagnosis(
      code = cleanCode,
      title = title,
      systemAffected = system,
      severity = severity,
      summary = summary,
      otherPossibleCauses = otherCauses,
      primaryPart = sortedCandidates.firstOrNull(),
      secondaryParts = sortedCandidates.drop(1).take(3),
      isExactCodeMatch = isExact,
    )
  }

  private fun fallbackByPrefix(code: String): RuleOutput {
    return when {
      code.startsWith("P03") ->
        RuleOutput(
          title = "Powertrain Ignition / Timing Fault ($code)",
          systemAffected = "Ignition System",
          severity = CodeSeverity.HIGH,
          summary =
            "OBD-II P03xx series codes point to cylinder misfires or ignition coil primary/secondary faults. Spark plugs and ignition coils are the most common starting point.",
          otherCauses =
            listOf(
              "Camshaft or crankshaft position sensor failure",
              "Fuel injector imbalance or wiring fault",
              "Mechanical compression loss",
            ),
          preferredIds = listOf("part_ngk_iridium_plugs", "part_denso_ignition_coil"),
          fallbackCats = listOf("Ignition"),
          isExact = false,
        )
      code.startsWith("P01") || code.startsWith("P02") || code.startsWith("P04") ->
        RuleOutput(
          title = "Air, Fuel & Emissions Control Fault ($code)",
          systemAffected = "Engine & Air/Fuel System",
          severity = CodeSeverity.MODERATE,
          summary =
            "OBD-II P01xx/P02xx/P04xx codes involve intake airflow, oil/filter maintenance, or combustion efficiency. Fresh intake/oil filtration and plugs are the most common service items.",
          otherCauses =
            listOf(
              "Oxygen sensor or EVAP purge valve malfunction",
              "Vacuum or intake manifold leak",
              "Fuel pressure regulator issue",
            ),
          preferredIds =
            listOf("part_kn_air_filter", "part_mobil1_oil_filter", "part_denso_cabin_filter"),
          fallbackCats = listOf("Engine & Filters", "Ignition"),
          isExact = false,
        )
      code.startsWith("P") ->
        RuleOutput(
          title = "Powertrain General Trouble Code ($code)",
          systemAffected = "Engine & Electrical Support",
          severity = CodeSeverity.MODERATE,
          summary =
            "General powertrain alert. Ensuring clean oil filtration and strong 12V battery voltage prevents secondary sensor faults.",
          otherCauses =
            listOf(
              "Sensor wiring harness corrosion or open ground",
              "Transmission or drivetrain solenoid issue",
              "Software calibration or PCM fault",
            ),
          preferredIds = listOf("part_mobil1_oil_filter", "part_optima_yellowtop"),
          fallbackCats = listOf("Engine & Filters", "Electrical"),
          isExact = false,
        )
      code.startsWith("C") ->
        RuleOutput(
          title = "Chassis, Braking & Suspension Code ($code)",
          systemAffected = "Brakes & Suspension",
          severity = CodeSeverity.HIGH,
          summary =
            "Chassis C-series codes indicate ABS braking, wheel speed, or suspension damper faults. Inspecting worn brake pads, rotors, and strut hardware is recommended.",
          otherCauses =
            listOf(
              "Damaged ABS wheel sensor or steering angle sensor",
              "Subframe or wheel alignment issue",
              "Hydraulic brake booster or ABS module fault",
            ),
          preferredIds =
            listOf("part_akebono_pads_camry", "part_bilstein_b6_struts", "part_moog_swaybar_link"),
          fallbackCats = listOf("Brakes", "Suspension"),
          isExact = false,
        )
      code.startsWith("B") ->
        RuleOutput(
          title = "Body & Lighting Electrical Code ($code)",
          systemAffected = "Lighting & Body Electrical",
          severity = CodeSeverity.LOW,
          summary =
            "Body B-series codes commonly trace back to exterior bulb resistance faults or weak auxiliary battery voltage.",
          otherCauses =
            listOf(
              "Blown fuse, relay, or corroded connector",
              "Body control module or switch failure",
              "Airbag/restraint sensor fault (if SRS light is on)",
            ),
          preferredIds = listOf("part_philips_led_headlight", "part_optima_yellowtop"),
          fallbackCats = listOf("Lighting", "Electrical"),
          isExact = false,
        )
      else ->
        RuleOutput(
          title = "Network & Module Voltage Code ($code)",
          systemAffected = "Electrical & Charging System",
          severity = CodeSeverity.MODERATE,
          summary =
            "Network U-series codes frequently appear when a weak 12V battery drops below 11.5V during cranking.",
          otherCauses =
            listOf(
              "CAN bus wiring short or open circuit",
              "Alternator voltage regulator failure",
              "Faulty control module",
            ),
          preferredIds = listOf("part_optima_yellowtop", "part_noco_gb40_booster"),
          fallbackCats = listOf("Electrical"),
          isExact = false,
        )
    }
  }

  private data class RuleOutput(
    val title: String,
    val systemAffected: String,
    val severity: CodeSeverity,
    val summary: String,
    val otherCauses: List<String>,
    val preferredIds: List<String>,
    val fallbackCats: List<String>,
    val isExact: Boolean,
  )
}
