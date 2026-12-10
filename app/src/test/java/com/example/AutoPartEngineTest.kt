package com.example

import com.example.data.local.CatalogSeedData
import com.example.data.local.SavedVehicleEntity
import com.example.domain.BestPartPriority
import com.example.domain.CommissionCalculator
import com.example.domain.CompatibilityStatus
import com.example.domain.GarageSpecialsEngine
import com.example.domain.LegalDisclaimers
import com.example.domain.MatchScoringEngine
import com.example.domain.RepairBuddyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoPartEngineTest {

  private val camry2021 =
    SavedVehicleEntity(
      id = 1,
      year = 2021,
      make = "Toyota",
      model = "Camry",
      engineTrim = "2.5L I4 SE",
      nickname = "Daily",
      isActive = true,
    )

  private val f1502019 =
    SavedVehicleEntity(
      id = 2,
      year = 2019,
      make = "Ford",
      model = "F-150",
      engineTrim = "3.5L EcoBoost XLT",
      nickname = "Truck",
      isActive = true,
    )

  private val bmw2020 =
    SavedVehicleEntity(
      id = 3,
      year = 2020,
      make = "BMW",
      model = "330i",
      engineTrim = "2.0L TwinPower Turbo",
      nickname = "Euro Sedan",
      isActive = true,
    )

  @Test
  fun strictCompatibilityRejectsWrongModelAndWrongTrim() {
    val rankedForCamry =
      MatchScoringEngine.buildRankedParts(
        parts = CatalogSeedData.parts,
        compatByPart = CatalogSeedData.compatibility.groupBy { it.partId },
        offersByPart = CatalogSeedData.supplierOffers.groupBy { it.partId },
        reviewsByPart = CatalogSeedData.reviews.groupBy { it.partId },
        activeVehicle = camry2021,
        priority = BestPartPriority.BALANCED,
      )

    val akebonoCamry = rankedForCamry.first { it.part.id == "part_akebono_pads_camry" }
    val bremboF150 = rankedForCamry.first { it.part.id == "part_brembo_rotor_f150" }

    assertEquals(CompatibilityStatus.EXACT_FIT, akebonoCamry.compatibilityStatus)
    assertEquals(CompatibilityStatus.NOT_COMPATIBLE, bremboF150.compatibilityStatus)

    val camryV6 = camry2021.copy(engineTrim = "3.5L V6 XSE")
    val rankedForCamryV6 =
      MatchScoringEngine.buildRankedParts(
        parts = CatalogSeedData.parts,
        compatByPart = CatalogSeedData.compatibility.groupBy { it.partId },
        offersByPart = CatalogSeedData.supplierOffers.groupBy { it.partId },
        reviewsByPart = CatalogSeedData.reviews.groupBy { it.partId },
        activeVehicle = camryV6,
        priority = BestPartPriority.BALANCED,
      )
    val akebonoV6 = rankedForCamryV6.first { it.part.id == "part_akebono_pads_camry" }
    assertEquals(CompatibilityStatus.NOT_COMPATIBLE, akebonoV6.compatibilityStatus)
  }

  @Test
  fun repairBuddyDiagnosesCodeAndIncludesDisclaimer() {
    val rankedForF150 =
      MatchScoringEngine.buildRankedParts(
        parts = CatalogSeedData.parts,
        compatByPart = CatalogSeedData.compatibility.groupBy { it.partId },
        offersByPart = CatalogSeedData.supplierOffers.groupBy { it.partId },
        reviewsByPart = CatalogSeedData.reviews.groupBy { it.partId },
        activeVehicle = f1502019,
        priority = BestPartPriority.BALANCED,
      )

    val diagnosis = RepairBuddyEngine.diagnose("p0304", rankedForF150, f1502019)
    assertNotNull(diagnosis)
    assertEquals("P0304", diagnosis?.code)
    assertEquals("part_denso_ignition_coil", diagnosis?.primaryPart?.part?.id)
    assertEquals(CompatibilityStatus.EXACT_FIT, diagnosis?.primaryPart?.compatibilityStatus)
    assertTrue(RepairBuddyEngine.DISCLAIMER_TEXT.contains("no guarantee"))
  }

  @Test
  fun commissionCalculatorAppliesFairRateAndTagsUrls() {
    assertEquals(5.0, CommissionCalculator.calculateCommission(100.0, 5.0), 0.001)
    assertEquals(3.25, CommissionCalculator.calculateCommission(64.95, 5.0), 0.001)
    assertEquals(10.0, CommissionCalculator.clampFairRate(25.0), 0.001)
    assertEquals(2.0, CommissionCalculator.clampFairRate(0.5), 0.001)

    val tagged =
      CommissionCalculator.appendPartnerTag("https://www.rockauto.com/en/partsearch/?partnum=ACT1879", 5.0)
    assertTrue(tagged.contains("ref=autopartbuddy"))
    assertTrue(tagged.contains("&partner_rate=5.0"))

    val customAmazon =
      CommissionCalculator.appendPartnerTag(
        supplierUrl = "https://www.amazon.com/s?k=Akebono+ACT1879",
        ratePercent = 6.5,
        partnerTag = "chrisgarage",
        amazonTag = "chrisparts-20",
      )
    assertTrue(customAmazon.contains("ref=chrisgarage"))
    assertTrue(customAmazon.contains("tag=chrisparts-20"))

    val csv =
      CommissionCalculator.buildCommissionCsvStatement(
        orders =
          listOf(
            com.example.data.local.OrderEntity(
              id = "ORD-123ABC",
              supplierName = "Tire Rack",
              itemsSummary = "4× Michelin Defender 2",
              totalAmount = 875.96,
              status = "Order Confirmed",
              vehicleLabel = "2021 Toyota Camry",
              supplierUrl = customAmazon,
              commissionRatePercent = 5.0,
              commissionEarned = 43.80,
              estimatedArrival = "ETA: 1-2 Days",
            )
          ),
        partnerTag = "chrisgarage",
        affiliateNetworkId = "IMP-9981",
        payoutEmail = "owner@example.com",
      )
    assertTrue(csv.contains("ORD-123ABC"))
    assertTrue(csv.contains("43.80"))
    assertTrue(csv.contains("IMP-9981"))
  }

  @Test
  fun catalogIncludesTiresSalvageEuroSuppliersAndCustomerEtas() {
    val rankedBmw =
      MatchScoringEngine.buildRankedParts(
        parts = CatalogSeedData.parts,
        compatByPart = CatalogSeedData.compatibility.groupBy { it.partId },
        offersByPart = CatalogSeedData.supplierOffers.groupBy { it.partId },
        reviewsByPart = CatalogSeedData.reviews.groupBy { it.partId },
        activeVehicle = bmw2020,
        priority = BestPartPriority.BALANCED,
      )

    val ps4s = rankedBmw.first { it.part.id == "part_michelin_ps4s" }
    assertEquals(CompatibilityStatus.EXACT_FIT, ps4s.compatibilityStatus)
    assertTrue(ps4s.offers.any { it.supplierName == "Tire Rack" })
    assertTrue(ps4s.offers.any { it.supplierName == "Discount Tire" })

    val bmwEngine = rankedBmw.first { it.part.id == "part_salvage_bmw_engine" }
    assertEquals(CompatibilityStatus.EXACT_FIT, bmwEngine.compatibilityStatus)
    assertTrue(bmwEngine.part.conditionTag.contains("Salvage"))
    assertTrue(bmwEngine.offers.all { it.deliveryEstimate.isNotBlank() })

    val supplierNames = CatalogSeedData.supplierOffers.map { it.supplierName }.toSet()
    assertTrue(supplierNames.contains("FCP Euro"))
    assertTrue(supplierNames.contains("ECS Tuning"))
    assertTrue(supplierNames.contains("AsianOEM Direct"))
    assertTrue(supplierNames.contains("LKQ Pick Your Part"))
    assertTrue(supplierNames.contains("Tire Rack"))
    assertTrue(supplierNames.contains("Discount Tire"))
  }

  @Test
  fun legalDisclaimersCoverAllLiabilitySurfaces() {
    assertTrue(LegalDisclaimers.APP_LIMITATION_OF_LIABILITY.contains("AS IS"))
    assertTrue(LegalDisclaimers.APP_LIMITATION_OF_LIABILITY.contains("not liable"))
    assertTrue(LegalDisclaimers.FITMENT_VERIFICATION.contains("not a guarantee"))
    assertTrue(LegalDisclaimers.REPAIR_BUDDY_DIAGNOSTIC.contains("no guarantee"))
    assertTrue(LegalDisclaimers.SALVAGE_AND_USED_PARTS.contains("AS-IS"))
    assertTrue(LegalDisclaimers.TIRE_AND_SAFETY_CRITICAL.contains("door-jamb"))
    assertTrue(LegalDisclaimers.THIRD_PARTY_SUPPLIER_AND_ETA.contains("non-binding"))
    assertTrue(LegalDisclaimers.PARTNER_COMMISSION_DISCLOSURE.contains("FTC"))
  }

  @Test
  fun garageSpecialsMatchSavedVehiclesOnly() {
    val compatByPart = CatalogSeedData.compatibility.groupBy { it.partId }
    val offersByPart = CatalogSeedData.supplierOffers.groupBy { it.partId }

    assertTrue(
      GarageSpecialsEngine.findGarageSpecials(
        emptyList(),
        CatalogSeedData.parts,
        compatByPart,
        offersByPart,
      ).isEmpty()
    )

    val specials =
      GarageSpecialsEngine.findGarageSpecials(
        savedVehicles = listOf(camry2021, f1502019),
        parts = CatalogSeedData.parts,
        compatByPart = compatByPart,
        offersByPart = offersByPart,
      )
    assertTrue(specials.isNotEmpty())
    assertTrue(specials.all { it.discountPercent >= 10 && it.salePrice < it.regularPrice })
    assertTrue(specials.any { it.vehicleLabel == "2021 Toyota Camry" })
    assertTrue(specials.any { it.vehicleLabel == "2019 Ford F-150" })
    assertTrue(specials.none { it.vehicleLabel.contains("BMW") })
  }
}
