package com.example.data.local

object CatalogSeedData {

  data class VehiclePreset(
    val year: Int,
    val make: String,
    val model: String,
    val engineTrim: String,
  )

  val vehiclePresets: List<VehiclePreset> =
    listOf(
      VehiclePreset(2021, "Toyota", "Camry", "2.5L I4 SE"),
      VehiclePreset(2020, "Honda", "Civic", "1.5L Turbo EX"),
      VehiclePreset(2019, "Ford", "F-150", "3.5L EcoBoost XLT"),
      VehiclePreset(2022, "Subaru", "Outback", "2.5L Boxer Limited"),
      VehiclePreset(2020, "BMW", "330i", "2.0L TwinPower Turbo"),
      VehiclePreset(2021, "Volkswagen", "GTI", "2.0L TSI Autobahn"),
      VehiclePreset(2020, "Mercedes-Benz", "C300", "2.0L Turbo 4MATIC"),
      VehiclePreset(2018, "Chevrolet", "Silverado 1500", "5.3L V8 LT"),
      VehiclePreset(2021, "Jeep", "Wrangler", "3.6L Pentastar Rubicon"),
      VehiclePreset(2023, "Hyundai", "Tucson", "2.5L AWD SEL"),
    )

  val defaultGarageVehicles: List<SavedVehicleEntity> =
    listOf(
      SavedVehicleEntity(
        year = 2021,
        make = "Toyota",
        model = "Camry",
        engineTrim = "2.5L I4 SE",
        nickname = "Daily Sedan",
        isActive = true,
      ),
      SavedVehicleEntity(
        year = 2019,
        make = "Ford",
        model = "F-150",
        engineTrim = "3.5L EcoBoost XLT",
        nickname = "Work Truck",
        isActive = false,
      ),
    )

  val parts: List<PartEntity> =
    listOf(
      PartEntity(
        id = "part_akebono_pads_camry",
        name = "Akebono ProACT Ultra-Premium Ceramic Brake Pad Set",
        brand = "Akebono",
        partNumber = "ACT1879",
        category = "Brakes",
        shortDescription =
          "OE-formulated ceramic compound engineered for whisper-quiet stopping, ultra-low brake dust, and zero rotor scoring.",
        specsSummary = "Ceramic • Stainless Hardware Included • Low-Dust OE Match",
        warranty = "3-Year / 36,000 mi",
        imageKey = "brakes",
        isUniversal = false,
        position = "Front Axle",
      ),
      PartEntity(
        id = "part_powerstop_z23_kit",
        name = "PowerStop Z23 Evolution Sport Drilled & Slotted Brake Kit",
        brand = "PowerStop",
        partNumber = "K7924",
        category = "Brakes",
        shortDescription =
          "Carbon-fiber ceramic pads paired with zinc-plated cross-drilled and slotted rotors for cooler mountain and highway braking.",
        specsSummary = "Drilled & Slotted Rotors • Carbon-Ceramic Pads • Zinc Plated",
        warranty = "3-Year / 36,000 mi",
        imageKey = "brakes",
        isUniversal = false,
        position = "Front Axle",
      ),
      PartEntity(
        id = "part_bosch_quietcast_pads",
        name = "Bosch QuietCast Premium Semi-Metallic Brake Pads",
        brand = "Bosch",
        partNumber = "BC1879",
        category = "Brakes",
        shortDescription =
          "Molded shim technology with copper-free friction formulation for dependable cold-bite stopping power.",
        specsSummary = "Molded Shim • Copper-Free • Budget Value Pick",
        warranty = "2-Year / 24,000 mi",
        imageKey = "brakes",
        isUniversal = false,
        position = "Front Axle",
      ),
      PartEntity(
        id = "part_brembo_rotor_f150",
        name = "Brembo UV Coated Vented Front Brake Rotor (Pair)",
        brand = "Brembo",
        partNumber = "09.C882.11",
        category = "Brakes",
        shortDescription =
          "High-carbon cast iron rotors with UV corrosion-resistant coating for heavy towing and daily truck duty.",
        specsSummary = "High-Carbon Iron • UV Anti-Rust Coat • Heavy Duty",
        warranty = "2-Year Unlimited Miles",
        imageKey = "brakes",
        isUniversal = false,
        position = "Front Axle",
      ),
      PartEntity(
        id = "part_mobil1_oil_filter",
        name = "Mobil 1 Extended Performance Spin-On Oil Filter",
        brand = "Mobil 1",
        partNumber = "M1-103A",
        category = "Engine & Filters",
        shortDescription =
          "Synthetic blend media removes 99.6% of contaminants and supports extended 20,000-mile synthetic oil intervals.",
        specsSummary = "99.6% Efficiency • Silicone Anti-Drainback Valve • 20k mi Rated",
        warranty = "1-Year / 20,000 mi",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Block",
      ),
      PartEntity(
        id = "part_wix_xp_filter",
        name = "WIX XP Heavy-Duty Synthetic Engine Oil Filter",
        brand = "WIX",
        partNumber = "57047XP",
        category = "Engine & Filters",
        shortDescription =
          "Wire-backed 100% synthetic glass media designed for turbocharged and direct-injection engines.",
        specsSummary = "Wire-Backed Media • Turbo Safe • Nitrile Gasket",
        warranty = "1-Year / 15,000 mi",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Block",
      ),
      PartEntity(
        id = "part_kn_air_filter",
        name = "K&N High-Flow Washable Engine Air Filter",
        brand = "K&N",
        partNumber = "33-2443",
        category = "Engine & Filters",
        shortDescription =
          "Oiled cotton gauze drop-in filter engineered to boost throttle response and last the lifetime of your vehicle.",
        specsSummary = "Washable & Reusable • Up to 50% More Airflow • Drop-In",
        warranty = "10-Year / Million Mile",
        imageKey = "engine",
        isUniversal = false,
        position = "Air Intake Box",
      ),
      PartEntity(
        id = "part_denso_cabin_filter",
        name = "DENSO First Time Fit Activated Charcoal Cabin Filter",
        brand = "DENSO",
        partNumber = "454-2009",
        category = "Engine & Filters",
        shortDescription =
          "Dual-layer activated carbon filtration captures pollen, road dust, and exhaust odors inside the cabin.",
        specsSummary = "Activated Carbon • OE Fitment • 5-Min Install",
        warranty = "1-Year Limited",
        imageKey = "engine",
        isUniversal = false,
        position = "Glovebox Housing",
      ),
      PartEntity(
        id = "part_ngk_iridium_plugs",
        name = "NGK Laser Iridium Spark Plugs (4-Pack)",
        brand = "NGK",
        partNumber = "ILKAR7B11-4PK",
        category = "Ignition",
        shortDescription =
          "Laser-welded iridium center electrode and platinum ground disc deliver crisp cold starts and peak fuel economy.",
        specsSummary = "Pre-Gapped 0.044\" • Laser Iridium • 100k mi Service Life",
        warranty = "3-Year / 60,000 mi",
        imageKey = "engine",
        isUniversal = false,
        position = "Cylinder Head",
      ),
      PartEntity(
        id = "part_denso_ignition_coil",
        name = "DENSO Direct Ignition Coil-On-Plug Pack",
        brand = "DENSO",
        partNumber = "673-1310",
        category = "Ignition",
        shortDescription =
          "Genuine OEM supplier coil pack eliminates cylinder misfires and restores smooth idle and acceleration.",
        specsSummary = "OEM Spec • High-Dielectric Epoxy • Direct Plug-In",
        warranty = "2-Year Unlimited Miles",
        imageKey = "engine",
        isUniversal = false,
        position = "Cylinder Head",
      ),
      PartEntity(
        id = "part_bilstein_b6_struts",
        name = "Bilstein B6 Performance Monotube Strut & Shock Assembly",
        brand = "Bilstein",
        partNumber = "22-266477",
        category = "Suspension",
        shortDescription =
          "Gas-pressurized monotube dampers improve lane-change stability, body control, and rough-road comfort.",
        specsSummary = "Monotube Gas Pressure • Digressive Valving • OE Spring Fit",
        warranty = "Limited Lifetime",
        imageKey = "suspension",
        isUniversal = false,
        position = "Front & Rear",
      ),
      PartEntity(
        id = "part_kyb_excelg_strut",
        name = "KYB Strut-Plus Complete Corner Assembly",
        brand = "KYB",
        partNumber = "SR4620",
        category = "Suspension",
        shortDescription =
          "Pre-assembled strut, coil spring, and upper mount restores factory ride height without spring compressor tools.",
        specsSummary = "Pre-Assembled • Includes Mount & Spring • OE Ride",
        warranty = "Limited Lifetime",
        imageKey = "suspension",
        isUniversal = false,
        position = "Front Left / Right",
      ),
      PartEntity(
        id = "part_moog_swaybar_link",
        name = "MOOG Problem Solver Greaseable Sway Bar End Link",
        brand = "MOOG",
        partNumber = "K750864",
        category = "Suspension",
        shortDescription =
          "Greaseable socket design flushes contaminants and eliminates front-end clunking over bumps.",
        specsSummary = "Greaseable Zerk Fitting • Wrench Flats • Sealed Boot",
        warranty = "Limited Lifetime",
        imageKey = "suspension",
        isUniversal = false,
        position = "Front Stabilizer",
      ),
      PartEntity(
        id = "part_optima_yellowtop",
        name = "Optima YellowTop D35 AGM Dual-Purpose Battery",
        brand = "Optima",
        partNumber = "D35-925",
        category = "Electrical",
        shortDescription =
          "SpiralCell AGM technology delivers 620 Cold Cranking Amps and 15x vibration resistance for modern electronics.",
        specsSummary = "620 CCA • Spill-Proof AGM • 3x Cycle Life",
        warranty = "3-Year Free Replacement",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Bay Tray",
      ),
      PartEntity(
        id = "part_noco_gb40_booster",
        name = "NOCO Boost Plus GB40 1000A UltraSafe Lithium Jump Starter",
        brand = "NOCO",
        partNumber = "GB40",
        category = "Electrical",
        shortDescription =
          "Compact spark-proof lithium jump pack starts up to 6.0L gas and 3.0L diesel engines in seconds.",
        specsSummary = "1000 Amps • Spark-Proof Clamps • USB-C Power Bank",
        warranty = "1-Year Manufacturer",
        imageKey = "suspension",
        isUniversal = true,
        position = "Universal Glovebox / Trunk",
      ),
      PartEntity(
        id = "part_philips_led_headlight",
        name = "Philips Ultinon Pro9000 LED Headlight Bulbs (Pair)",
        brand = "Philips",
        partNumber = "11342U90CWX2",
        category = "Lighting",
        shortDescription =
          "5800K cool daylight beam with precision OEM filament geometry for sharp cutoff and zero oncoming glare.",
        specsSummary = "5800K Cool White • +250% Brightness • Compact Fanless",
        warranty = "3-Year Warranty",
        imageKey = "lighting",
        isUniversal = true,
        position = "Headlight Housing",
      ),
      PartEntity(
        id = "part_euro_zimmermann_brakes",
        name = "Zimmermann Coat-Z Euro Rotor & Textar Brake Pad Kit",
        brand = "Zimmermann / Textar",
        partNumber = "ZIM-34116860",
        category = "Brakes",
        shortDescription =
          "German OEM-spec anti-corrosion coated rotors paired with low-dust Textar ePad ceramic pads for European sedans.",
        specsSummary = "Coat-Z Anti-Rust • ECE R90 Certified • Euro OEM Spec",
        warranty = "Lifetime via FCP / 2-Yr OEM",
        imageKey = "brakes",
        isUniversal = false,
        position = "Front Axle",
        conditionTag = "New Euro OEM",
      ),
      PartEntity(
        id = "part_salvage_camry_engine",
        name = "Toyota A25A-FKS 2.5L I4 Complete Engine Assembly (Tested Pull)",
        brand = "Toyota OEM Salvage",
        partNumber = "A25A-FKS-41K",
        category = "Engines",
        shortDescription =
          "Compression-tested 185 PSI across all 4 cylinders. Pulled from rust-free rear-collision donor with 41,800 miles.",
        specsSummary = "41,800 Donor Mi • 185 PSI Compression • Harness & Intake Included",
        warranty = "6-Month / 6,000 mi Yard Warranty",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Bay",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_f150_engine",
        name = "Ford 3.5L EcoBoost V6 Twin-Turbo Long Block Engine",
        brand = "Ford OEM Salvage",
        partNumber = "35ECO-53K-G2",
        category = "Engines",
        shortDescription =
          "Gen-2 dual-injection 3.5L EcoBoost assembly. Borescope & oil-pressure verified at 53,200 miles.",
        specsSummary = "53,200 Donor Mi • Turbos Inspected • Leak-Down Passed",
        warranty = "1-Year Powertrain Warranty",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Bay",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_civic_engine",
        name = "Honda L15B7 1.5L VTEC Turbo Engine Assembly",
        brand = "Honda OEM Salvage",
        partNumber = "L15B7-36K",
        category = "Engines",
        shortDescription =
          "Low-mileage 36,500-mile L15B7 complete engine pull with turbocharger and high-pressure fuel pump attached.",
        specsSummary = "36,500 Donor Mi • Run-Tested • Includes Turbo Assembly",
        warranty = "6-Month Yard Warranty",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Bay",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_bmw_engine",
        name = "BMW B46 / B48 2.0L TwinPower Turbo Engine Assembly",
        brand = "BMW OEM Salvage",
        partNumber = "B46B20-38K",
        category = "Engines",
        shortDescription =
          "Clean-title European donor engine pulled at 38,400 miles. Vanos timing and oil filter housing verified leak-free.",
        specsSummary = "38,400 Donor Mi • Compression Tested • Euro Donor",
        warranty = "1-Year / 12,000 mi Warranty",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Bay",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_camry_trans",
        name = "Toyota UB80E 8-Speed Automatic Transmission Assembly",
        brand = "Aisin / Toyota Salvage",
        partNumber = "UB80E-39K",
        category = "Transmissions",
        shortDescription =
          "Smooth-shifting 8-speed automatic transaxle with torque converter included. Fluid inspected clean cherry red at 39,400 miles.",
        specsSummary = "39,400 Donor Mi • Torque Converter Included • Dyno Checked",
        warranty = "6-Month / Unlimited Mile",
        imageKey = "suspension",
        isUniversal = false,
        position = "Drivetrain",
        conditionTag = "Salvage Yard • Tested",
      ),
      PartEntity(
        id = "part_salvage_f150_trans",
        name = "Ford 10R80 / 10-Speed Automatic Transmission Assembly",
        brand = "Ford / GM Salvage",
        partNumber = "10R80-49K",
        category = "Transmissions",
        shortDescription =
          "Heavy-duty 10-speed automatic transmission pulled from 49,000-mile fleet donor. Valve body and solenoids bench tested.",
        specsSummary = "49,000 Donor Mi • 4WD/RWD Tag Matched • Converter Included",
        warranty = "1-Year Powertrain Warranty",
        imageKey = "suspension",
        isUniversal = false,
        position = "Drivetrain",
        conditionTag = "Salvage Yard • Tested",
      ),
      PartEntity(
        id = "part_salvage_bmw_trans",
        name = "ZF 8HP50 8-Speed Sport Automatic Transmission (Euro)",
        brand = "ZF / BMW Salvage",
        partNumber = "ZF-8HP50-44K",
        category = "Transmissions",
        shortDescription =
          "Genuine ZF 8-speed Euro transmission with mechatronics unit intact. Pulled at 44,100 miles, ready for VIN coding.",
        specsSummary = "44,100 Donor Mi • Mechatronics Intact • Euro OEM",
        warranty = "1-Year Euro Yard Warranty",
        imageKey = "suspension",
        isUniversal = false,
        position = "Drivetrain",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_headlight_oem",
        name = "OEM Factory LED Headlamp Housing (Salvage Grade A Pull)",
        brand = "OEM Salvage Network",
        partNumber = "OEM-HL-GRDA",
        category = "Salvage Yard",
        shortDescription =
          "Genuine factory LED headlamp assembly with intact mounting tabs and crystal-clear UV-coated lens from 28k-mile donor.",
        specsSummary = "28,000 Donor Mi • All Tabs Intact • Ballast Included",
        warranty = "90-Day Yard Replacement",
        imageKey = "lighting",
        isUniversal = false,
        position = "Front Left / Right",
        conditionTag = "Salvage Yard • Grade A",
      ),
      PartEntity(
        id = "part_salvage_alternator_oem",
        name = "OEM High-Output 150A Alternator (Bench-Tested Salvage Pull)",
        brand = "Denso / Valeo Salvage",
        partNumber = "ALT-150A-44K",
        category = "Salvage Yard",
        shortDescription =
          "Original equipment 150-amp alternator bench-tested at 14.4V under load. Pulled from 44,000-mile donor vehicle.",
        specsSummary = "44,000 Donor Mi • 14.4V Load Tested • Quiet Bearings",
        warranty = "6-Month Yard Warranty",
        imageKey = "engine",
        isUniversal = false,
        position = "Engine Accessory Belt",
        conditionTag = "Salvage Yard • Tested",
      ),
      PartEntity(
        id = "part_michelin_defender2",
        name = "Michelin Defender 2 All-Season Touring Tire (235/45R18 94V)",
        brand = "Michelin",
        partNumber = "MICH-DEF2-2354518",
        category = "Tires",
        shortDescription =
          "80,000-mile treadwear touring all-season tire engineered with Locking 3D Sipes for wet braking confidence and quiet highway comfort.",
        specsSummary = "235/45R18 94V • 80,000-Mile Treadwear • M+S All-Season",
        warranty = "80,000-Mile Treadwear / 6-Year",
        imageKey = "tires",
        isUniversal = false,
        position = "All 4 Wheels",
        conditionTag = "New Tire",
      ),
      PartEntity(
        id = "part_michelin_ps4s",
        name = "Michelin Pilot Sport 4S Ultra-High Performance Summer Tire (225/45R18 XL)",
        brand = "Michelin",
        partNumber = "MICH-PS4S-2254518",
        category = "Tires",
        shortDescription =
          "Dual-compound motorsport-derived tire delivering razor-sharp dry steering response and class-leading wet grip for European sport sedans.",
        specsSummary = "225/45R18 95Y XL • Bi-Compound Tread • Max Performance Summer",
        warranty = "30,000-Mile Treadwear",
        imageKey = "tires",
        isUniversal = false,
        position = "Front / Rear Wheels",
        conditionTag = "New Euro Tire",
      ),
      PartEntity(
        id = "part_bfg_ko2_at",
        name = "BFGoodrich All-Terrain T/A KO2 Off-Road Truck Tire (275/65R18 Load E)",
        brand = "BFGoodrich",
        partNumber = "BFG-KO2-2756518",
        category = "Tires",
        shortDescription =
          "CoreGard tough-sidewall 3PMSF snow-rated all-terrain tire built for heavy-duty trucks, towing, gravel, and deep trail traction.",
        specsSummary = "275/65R18 123R E • 3PMSF Severe Snow • CoreGard Sidewall",
        warranty = "50,000-Mile Treadwear",
        imageKey = "tires",
        isUniversal = false,
        position = "All 4 Wheels / Spare",
        conditionTag = "New Truck Tire",
      ),
      PartEntity(
        id = "part_continental_dws06",
        name = "Continental ExtremeContact DWS06 Plus Ultra-High Performance Tire",
        brand = "Continental",
        partNumber = "CONT-DWS06P-2254018",
        category = "Tires",
        shortDescription =
          "SportPlus Technology all-season tire with Tuned Performance Indicators (D-W-S) for year-round dry, wet, and light snow grip.",
        specsSummary = "225/40R18 92Y XL • 50,000-Mile Warranty • D-W-S Tread Indicators",
        warranty = "50,000-Mile / 1-Year Road Hazard",
        imageKey = "tires",
        isUniversal = false,
        position = "All 4 Wheels",
        conditionTag = "New Tire",
      ),
    )

  val compatibility: List<PartCompatibilityEntity> =
    listOf(
      // Akebono ACT1879
      PartCompatibilityEntity(0, "part_akebono_pads_camry", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Fits L, LE, SE, XLE, XSE • Electronic parking brake rear differs"),
      PartCompatibilityEntity(0, "part_akebono_pads_camry", 2019, 2024, "Toyota", "RAV4", "2.5L I4", "Direct OE front caliper fitment"),
      PartCompatibilityEntity(0, "part_akebono_pads_camry", 2020, 2024, "Hyundai", "Tucson", "2.5L AWD SEL", "Fits standard 305mm front rotor models"),
      // PowerStop K7924
      PartCompatibilityEntity(0, "part_powerstop_z23_kit", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Includes rotors + pads + hardware for 305mm front setup"),
      PartCompatibilityEntity(0, "part_powerstop_z23_kit", 2016, 2022, "Honda", "Civic", "1.5L Turbo", "Fits EX, EX-T, Touring sedan & hatchback"),
      PartCompatibilityEntity(0, "part_powerstop_z23_kit", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Fits Limited & Touring trims"),
      // Bosch BC1879
      PartCompatibilityEntity(0, "part_bosch_quietcast_pads", 2018, 2024, "Toyota", "Camry", "2.5L I4", "OE replacement pad set, front axle"),
      PartCompatibilityEntity(0, "part_bosch_quietcast_pads", 2016, 2022, "Honda", "Civic", "1.5L Turbo", "Fits Sedan & Coupe EX/LX"),
      // Brembo F-150 Rotors
      PartCompatibilityEntity(0, "part_brembo_rotor_f150", 2015, 2023, "Ford", "F-150", "3.5L EcoBoost", "Fits 6-lug 350mm front rotor configurations"),
      PartCompatibilityEntity(0, "part_brembo_rotor_f150", 2018, 2023, "Chevrolet", "Silverado 1500", "5.3L V8", "Fits 6-lug standard duty calipers"),
      PartCompatibilityEntity(0, "part_brembo_rotor_f150", 2018, 2024, "Jeep", "Wrangler", "3.6L Pentastar", "Fits Rubicon & Sahara heavy duty brake package"),
      // Mobil 1 Oil Filter
      PartCompatibilityEntity(0, "part_mobil1_oil_filter", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Spin-on 3/4-16 thread • Torque to 13 ft-lbs"),
      PartCompatibilityEntity(0, "part_mobil1_oil_filter", 2016, 2024, "Honda", "Civic", "1.5L Turbo", "Direct fitment for L15B7 & K20C2 engines"),
      PartCompatibilityEntity(0, "part_mobil1_oil_filter", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Top-mount filter housing fit"),
      PartCompatibilityEntity(0, "part_mobil1_oil_filter", 2021, 2024, "Hyundai", "Tucson", "2.5L AWD SEL", "Smartstream 2.5L direct spin-on"),
      // WIX XP Oil Filter
      PartCompatibilityEntity(0, "part_wix_xp_filter", 2015, 2024, "Ford", "F-150", "3.5L EcoBoost", "High-flow media rated for twin-turbo oil pressure"),
      PartCompatibilityEntity(0, "part_wix_xp_filter", 2016, 2023, "Chevrolet", "Silverado 1500", "5.3L V8", "22mm x 1.5 thread direct fit"),
      PartCompatibilityEntity(0, "part_wix_xp_filter", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "B46/B48 engine spec"),
      PartCompatibilityEntity(0, "part_wix_xp_filter", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Compatible with 0W-16 synthetic oil"),
      // K&N Air Filter
      PartCompatibilityEntity(0, "part_kn_air_filter", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Drops directly into factory airbox"),
      PartCompatibilityEntity(0, "part_kn_air_filter", 2016, 2021, "Honda", "Civic", "1.5L Turbo", "Fits 1.5L turbo factory intake housing"),
      PartCompatibilityEntity(0, "part_kn_air_filter", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Fits 2.5L naturally aspirated airbox"),
      // DENSO Cabin Filter
      PartCompatibilityEntity(0, "part_denso_cabin_filter", 2018, 2024, "Toyota", "Camry", "", "Fits all Camry trims behind glovebox"),
      PartCompatibilityEntity(0, "part_denso_cabin_filter", 2020, 2024, "Subaru", "Outback", "", "Direct tray replacement"),
      PartCompatibilityEntity(0, "part_denso_cabin_filter", 2021, 2024, "Hyundai", "Tucson", "", "Exact frame seal"),
      // NGK Spark Plugs
      PartCompatibilityEntity(0, "part_ngk_iridium_plugs", 2018, 2024, "Toyota", "Camry", "2.5L I4", "4-cylinder full set • 14mm thread reach"),
      PartCompatibilityEntity(0, "part_ngk_iridium_plugs", 2016, 2023, "Honda", "Civic", "1.5L Turbo", "Pre-gapped for turbo direct injection"),
      PartCompatibilityEntity(0, "part_ngk_iridium_plugs", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "OEM heat range 7"),
      PartCompatibilityEntity(0, "part_ngk_iridium_plugs", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Set of 4 for H4 Boxer"),
      // DENSO Ignition Coil
      PartCompatibilityEntity(0, "part_denso_ignition_coil", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Direct OEM coil-on-plug replacement"),
      PartCompatibilityEntity(0, "part_denso_ignition_coil", 2015, 2023, "Ford", "F-150", "3.5L EcoBoost", "Sold individually • 6 required for full V6"),
      PartCompatibilityEntity(0, "part_denso_ignition_coil", 2018, 2024, "Jeep", "Wrangler", "3.6L Pentastar", "Fits JL generation 3.6L"),
      // Bilstein B6
      PartCompatibilityEntity(0, "part_bilstein_b6_struts", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Works with factory coil springs"),
      PartCompatibilityEntity(0, "part_bilstein_b6_struts", 2015, 2023, "Ford", "F-150", "3.5L EcoBoost", "Stock height 4WD / RWD front & rear"),
      PartCompatibilityEntity(0, "part_bilstein_b6_struts", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "Excludes electronic adaptive M-suspension"),
      PartCompatibilityEntity(0, "part_bilstein_b6_struts", 2018, 2024, "Jeep", "Wrangler", "3.6L Pentastar", "0-1.5 inch lift compatible"),
      // KYB Strut-Plus
      PartCompatibilityEntity(0, "part_kyb_excelg_strut", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Complete pre-loaded strut assembly"),
      PartCompatibilityEntity(0, "part_kyb_excelg_strut", 2016, 2021, "Honda", "Civic", "1.5L Turbo", "Fits Sedan & Coupe"),
      PartCompatibilityEntity(0, "part_kyb_excelg_strut", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Restores OE ground clearance"),
      // MOOG Sway Bar Link
      PartCompatibilityEntity(0, "part_moog_swaybar_link", 2018, 2024, "Toyota", "Camry", "", "Fits Left or Right front stabilizer bar"),
      PartCompatibilityEntity(0, "part_moog_swaybar_link", 2015, 2023, "Ford", "F-150", "", "Heavy-duty ball stud upgrade"),
      PartCompatibilityEntity(0, "part_moog_swaybar_link", 2018, 2023, "Chevrolet", "Silverado 1500", "", "Direct bolt-on front link"),
      PartCompatibilityEntity(0, "part_moog_swaybar_link", 2016, 2022, "Honda", "Civic", "", "Fits all trims"),
      // Optima YellowTop
      PartCompatibilityEntity(0, "part_optima_yellowtop", 2018, 2024, "Toyota", "Camry", "", "Group 35 • Top post terminals"),
      PartCompatibilityEntity(0, "part_optima_yellowtop", 2020, 2024, "Subaru", "Outback", "", "Group 35 exact tray fit"),
      PartCompatibilityEntity(0, "part_optima_yellowtop", 2015, 2023, "Ford", "F-150", "", "Fits auxiliary & primary Group 35/48 adapters"),
      PartCompatibilityEntity(0, "part_optima_yellowtop", 2018, 2024, "Jeep", "Wrangler", "", "Winch-ready deep cycle AGM"),
      // Euro Zimmermann Brakes
      PartCompatibilityEntity(0, "part_euro_zimmermann_brakes", 2019, 2024, "BMW", "330i", "2.0L TwinPower Turbo", "Fits G20 standard & M-Sport 330mm front"),
      PartCompatibilityEntity(0, "part_euro_zimmermann_brakes", 2018, 2024, "Volkswagen", "GTI", "2.0L TSI", "Fits 312mm & 340mm Performance Package"),
      PartCompatibilityEntity(0, "part_euro_zimmermann_brakes", 2018, 2023, "Mercedes-Benz", "C300", "2.0L Turbo", "Fits W205 Sedan & Coupe front axle"),
      // Salvage Camry Engine
      PartCompatibilityEntity(0, "part_salvage_camry_engine", 2018, 2024, "Toyota", "Camry", "2.5L I4", "Exact A25A-FKS engine code • Direct swap"),
      PartCompatibilityEntity(0, "part_salvage_camry_engine", 2019, 2024, "Toyota", "RAV4", "2.5L I4", "Verify oil pan sump clearance"),
      // Salvage F-150 Engine
      PartCompatibilityEntity(0, "part_salvage_f150_engine", 2017, 2023, "Ford", "F-150", "3.5L EcoBoost", "Gen-2 port + direct injection V6"),
      // Salvage Civic Engine
      PartCompatibilityEntity(0, "part_salvage_civic_engine", 2016, 2022, "Honda", "Civic", "1.5L Turbo", "Fits EX, EX-T, Touring L15B7"),
      // Salvage BMW Engine
      PartCompatibilityEntity(0, "part_salvage_bmw_engine", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "B46/B48 TU1 complete long block"),
      // Salvage Camry Trans
      PartCompatibilityEntity(0, "part_salvage_camry_trans", 2018, 2024, "Toyota", "Camry", "2.5L I4", "UB80E 8-speed FWD automatic"),
      // Salvage F-150 Trans
      PartCompatibilityEntity(0, "part_salvage_f150_trans", 2018, 2023, "Ford", "F-150", "3.5L EcoBoost", "10R80 10-speed automatic • Confirm 2WD/4WD"),
      PartCompatibilityEntity(0, "part_salvage_f150_trans", 2019, 2023, "Chevrolet", "Silverado 1500", "5.3L V8", "10L80 variant matched by VIN"),
      // Salvage BMW Trans
      PartCompatibilityEntity(0, "part_salvage_bmw_trans", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "ZF 8HP50 RWD/xDrive matched by bellhousing"),
      PartCompatibilityEntity(0, "part_salvage_bmw_trans", 2019, 2023, "Mercedes-Benz", "C300", "2.0L Turbo", "9G-Tronic Euro swap option via yard VIN match"),
      // Salvage Headlight OEM
      PartCompatibilityEntity(0, "part_salvage_headlight_oem", 2018, 2024, "Toyota", "Camry", "", "OEM Bi-LED assembly • Specify Left/Right"),
      PartCompatibilityEntity(0, "part_salvage_headlight_oem", 2016, 2022, "Honda", "Civic", "", "OEM Touring LED housing"),
      PartCompatibilityEntity(0, "part_salvage_headlight_oem", 2018, 2023, "Ford", "F-150", "", "OEM Lariat/XLT LED housing"),
      PartCompatibilityEntity(0, "part_salvage_headlight_oem", 2019, 2024, "BMW", "330i", "", "G20 OEM LED adaptive headlamp"),
      PartCompatibilityEntity(0, "part_salvage_headlight_oem", 2020, 2024, "Subaru", "Outback", "", "Steering-responsive OEM LED"),
      // Salvage Alternator OEM
      PartCompatibilityEntity(0, "part_salvage_alternator_oem", 2018, 2024, "Toyota", "Camry", "2.5L I4", "150A Denso OEM regulator"),
      PartCompatibilityEntity(0, "part_salvage_alternator_oem", 2015, 2023, "Ford", "F-150", "3.5L EcoBoost", "200A/150A LIN-bus OEM pull"),
      PartCompatibilityEntity(0, "part_salvage_alternator_oem", 2016, 2022, "Honda", "Civic", "1.5L Turbo", "Mitsubishi/Denso OEM fit"),
      PartCompatibilityEntity(0, "part_salvage_alternator_oem", 2019, 2023, "BMW", "330i", "2.0L TwinPower Turbo", "Valeo 210A Euro OEM pull"),
      PartCompatibilityEntity(0, "part_salvage_alternator_oem", 2018, 2023, "Chevrolet", "Silverado 1500", "5.3L V8", "150A GM OEM tested pull"),
      // Tires: Michelin Defender 2
      PartCompatibilityEntity(0, "part_michelin_defender2", 2018, 2024, "Toyota", "Camry", "2.5L I4", "OEM 235/45R18 size for SE & XSE trims • Verify door-jamb placard"),
      PartCompatibilityEntity(0, "part_michelin_defender2", 2016, 2024, "Honda", "Civic", "1.5L Turbo", "Touring/EX-T 17\"–18\" touring fitment • Confirm rim diameter"),
      PartCompatibilityEntity(0, "part_michelin_defender2", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "Limited/Touring 18\" all-season touring spec"),
      PartCompatibilityEntity(0, "part_michelin_defender2", 2021, 2024, "Hyundai", "Tucson", "2.5L AWD SEL", "All-season highway crossover fitment"),
      // Tires: Michelin Pilot Sport 4S
      PartCompatibilityEntity(0, "part_michelin_ps4s", 2019, 2024, "BMW", "330i", "2.0L TwinPower Turbo", "G20 18\" Sport Line / M-Sport summer staggered or square fit"),
      PartCompatibilityEntity(0, "part_michelin_ps4s", 2018, 2024, "Volkswagen", "GTI", "2.0L TSI", "Autobahn & SE 18\" performance wheel spec"),
      PartCompatibilityEntity(0, "part_michelin_ps4s", 2018, 2023, "Mercedes-Benz", "C300", "2.0L Turbo", "W205 AMG-Line / 4MATIC 18\" wheel spec"),
      // Tires: BFGoodrich KO2 All-Terrain
      PartCompatibilityEntity(0, "part_bfg_ko2_at", 2015, 2024, "Ford", "F-150", "3.5L EcoBoost", "275/65R18 XLT/Lariat FX4 factory all-terrain size"),
      PartCompatibilityEntity(0, "part_bfg_ko2_at", 2018, 2024, "Chevrolet", "Silverado 1500", "5.3L V8", "LT/Z71 18\" off-road tire spec"),
      PartCompatibilityEntity(0, "part_bfg_ko2_at", 2018, 2024, "Jeep", "Wrangler", "3.6L Pentastar", "Rubicon & Willys trail/snow fitment"),
      // Tires: Continental ExtremeContact DWS06 Plus
      PartCompatibilityEntity(0, "part_continental_dws06", 2019, 2024, "BMW", "330i", "2.0L TwinPower Turbo", "All-season performance fitment for G20"),
      PartCompatibilityEntity(0, "part_continental_dws06", 2018, 2024, "Volkswagen", "GTI", "2.0L TSI", "225/40R18 factory GTI Autobahn size"),
      PartCompatibilityEntity(0, "part_continental_dws06", 2018, 2024, "Toyota", "Camry", "2.5L I4", "SE/XSE sporty all-season upgrade"),
      PartCompatibilityEntity(0, "part_continental_dws06", 2016, 2024, "Honda", "Civic", "1.5L Turbo", "EX/Touring sporty all-season fit"),
      PartCompatibilityEntity(0, "part_continental_dws06", 2020, 2024, "Subaru", "Outback", "2.5L Boxer", "AWD wet/light-snow performance fitment"),
    )

  val supplierOffers: List<SupplierOfferEntity> =
    listOf(
      // Akebono ACT1879
      SupplierOfferEntity("off_ake_rock", "part_akebono_pads_camry", "RockAuto", 54.79, 7.99, "2-4 Days • Ground", true, 34, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=ACT1879", "Best Price"),
      SupplierOfferEntity("off_ake_amz", "part_akebono_pads_camry", "Amazon Automotive", 64.95, 0.0, "Tomorrow • Free 1-Day", true, 18, "30-Day Free Returns", "https://www.amazon.com/s?k=Akebono+ACT1879", "Fastest Shipping"),
      SupplierOfferEntity("off_ake_az", "part_akebono_pads_camry", "AutoZone", 72.99, 0.0, "Today • Free Store Pickup", true, 6, "90-Day In-Store Return", "https://www.autozone.com/searchresult?searchText=ACT1879", "Same-Day Pickup"),
      SupplierOfferEntity("off_ake_adv", "part_akebono_pads_camry", "Advance Auto Parts", 69.49, 0.0, "Today • Curbside Pickup", true, 4, "45-Day Return", "https://shop.advanceautoparts.com/find/ACT1879", ""),

      // PowerStop K7924
      SupplierOfferEntity("off_ps_summit", "part_powerstop_z23_kit", "Summit Racing", 168.99, 0.0, "2 Days • Free Shipping", true, 14, "90-Day Guarantee", "https://www.summitracing.com/search?keyword=PowerStop+K7924", "Best Price"),
      SupplierOfferEntity("off_ps_rock", "part_powerstop_z23_kit", "RockAuto", 159.79, 14.50, "3-5 Days • Ground", true, 22, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=K7924", ""),
      SupplierOfferEntity("off_ps_amz", "part_powerstop_z23_kit", "Amazon Automotive", 179.95, 0.0, "Tomorrow • Prime 1-Day", true, 9, "30-Day Free Returns", "https://www.amazon.com/s?k=PowerStop+K7924", "Fastest Shipping"),
      SupplierOfferEntity("off_ps_or", "part_powerstop_z23_kit", "O'Reilly Auto Parts", 194.99, 0.0, "Today • Local Store Pickup", true, 3, "Limited Lifetime", "https://www.oreillyauto.com/search?q=K7924", "Same-Day Pickup"),

      // Bosch BC1879
      SupplierOfferEntity("off_bosch_rock", "part_bosch_quietcast_pads", "RockAuto", 36.89, 6.99, "3-4 Days • Ground", true, 41, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=BC1879", "Best Price"),
      SupplierOfferEntity("off_bosch_amz", "part_bosch_quietcast_pads", "Amazon Automotive", 44.99, 0.0, "Tomorrow • Free Shipping", true, 27, "30-Day Free Returns", "https://www.amazon.com/s?k=Bosch+BC1879", "Fastest Shipping"),
      SupplierOfferEntity("off_bosch_napa", "part_bosch_quietcast_pads", "NAPA Auto Parts", 51.49, 0.0, "Today • Ready in 30 min", true, 7, "60-Day Return", "https://www.napaonline.com/en/search?text=BC1879", "Same-Day Pickup"),

      // Brembo Rotors
      SupplierOfferEntity("off_brem_fcp", "part_brembo_rotor_f150", "FCP Euro", 142.00, 0.0, "2 Days • Lifetime Replacement", true, 12, "Lifetime Replacement", "https://www.fcpeuro.com/Products?keywords=09.C882.11", "Authorized OEM"),
      SupplierOfferEntity("off_brem_rock", "part_brembo_rotor_f150", "RockAuto", 129.90, 15.99, "3-5 Days • Heavy Freight", true, 19, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=09.C882.11", ""),
      SupplierOfferEntity("off_brem_summit", "part_brembo_rotor_f150", "Summit Racing", 139.95, 0.0, "2-3 Days • Free Shipping", true, 8, "90-Day Guarantee", "https://www.summitracing.com/search?keyword=Brembo+09.C882.11", "Best Price"),
      SupplierOfferEntity("off_brem_az", "part_brembo_rotor_f150", "AutoZone", 159.99, 0.0, "Today • Store Pickup", true, 4, "90-Day Return", "https://www.autozone.com/searchresult?searchText=09.C882.11", "Same-Day Pickup"),

      // Mobil 1 Oil Filter
      SupplierOfferEntity("off_m1_amz", "part_mobil1_oil_filter", "Amazon Automotive", 11.47, 0.0, "Tomorrow • Free 1-Day", true, 80, "30-Day Free Returns", "https://www.amazon.com/s?k=Mobil+1+M1-103A", "Best Price"),
      SupplierOfferEntity("off_m1_az", "part_mobil1_oil_filter", "AutoZone", 14.99, 0.0, "Today • Free Store Pickup", true, 24, "90-Day Return", "https://www.autozone.com/searchresult?searchText=M1-103A", "Same-Day Pickup"),
      SupplierOfferEntity("off_m1_or", "part_mobil1_oil_filter", "O'Reilly Auto Parts", 15.49, 0.0, "Today • Ready in 1 hr", true, 16, "90-Day Return", "https://www.oreillyauto.com/search?q=M1-103A", ""),
      SupplierOfferEntity("off_m1_rock", "part_mobil1_oil_filter", "RockAuto", 9.89, 4.99, "3-4 Days • Ground", true, 52, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=M1-103A", ""),

      // WIX XP Oil Filter
      SupplierOfferEntity("off_wix_rock", "part_wix_xp_filter", "RockAuto", 9.45, 4.99, "2-4 Days • Ground", true, 63, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=57047XP", ""),
      SupplierOfferEntity("off_wix_or", "part_wix_xp_filter", "O'Reilly Auto Parts", 14.99, 0.0, "Today • Store Pickup", true, 15, "90-Day Return", "https://www.oreillyauto.com/search?q=57047XP", "Same-Day Pickup"),
      SupplierOfferEntity("off_wix_napa", "part_wix_xp_filter", "NAPA Auto Parts", 13.79, 0.0, "Today • Curbside", true, 19, "60-Day Return", "https://www.napaonline.com/en/search?text=57047XP", "Best Price"),
      SupplierOfferEntity("off_wix_amz", "part_wix_xp_filter", "Amazon Automotive", 13.99, 0.0, "Tomorrow • Free Shipping", true, 30, "30-Day Free Returns", "https://www.amazon.com/s?k=WIX+57047XP", ""),

      // K&N Air Filter
      SupplierOfferEntity("off_kn_summit", "part_kn_air_filter", "Summit Racing", 54.99, 0.0, "2 Days • Free Shipping", true, 21, "90-Day Guarantee", "https://www.summitracing.com/search?keyword=33-2443", "Best Price"),
      SupplierOfferEntity("off_kn_amz", "part_kn_air_filter", "Amazon Automotive", 57.50, 0.0, "Tomorrow • Free 1-Day", true, 14, "30-Day Free Returns", "https://www.amazon.com/s?k=KN+33-2443", "Fastest Shipping"),
      SupplierOfferEntity("off_kn_az", "part_kn_air_filter", "AutoZone", 62.99, 0.0, "Today • Store Pickup", true, 5, "90-Day Return", "https://www.autozone.com/searchresult?searchText=33-2443", "Same-Day Pickup"),

      // DENSO Cabin Filter
      SupplierOfferEntity("off_denso_cab_rock", "part_denso_cabin_filter", "RockAuto", 14.22, 4.99, "2-4 Days • Ground", true, 45, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=454-2009", ""),
      SupplierOfferEntity("off_denso_cab_amz", "part_denso_cabin_filter", "Amazon Automotive", 18.40, 0.0, "Tomorrow • Free 1-Day", true, 31, "30-Day Free Returns", "https://www.amazon.com/s?k=DENSO+454-2009", "Best Price"),
      SupplierOfferEntity("off_denso_cab_adv", "part_denso_cabin_filter", "Advance Auto Parts", 23.99, 0.0, "Today • Store Pickup", true, 8, "45-Day Return", "https://shop.advanceautoparts.com/find/454-2009", "Same-Day Pickup"),

      // NGK Laser Iridium Spark Plugs
      SupplierOfferEntity("off_ngk_rock", "part_ngk_iridium_plugs", "RockAuto", 46.80, 5.99, "2-4 Days • Ground", true, 28, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=ILKAR7B11", "Best Price"),
      SupplierOfferEntity("off_ngk_fcp", "part_ngk_iridium_plugs", "FCP Euro", 55.00, 0.0, "2 Days • Free Shipping", true, 14, "Lifetime Replacement", "https://www.fcpeuro.com/Products?keywords=ILKAR7B11", "Authorized OEM"),
      SupplierOfferEntity("off_ngk_amz", "part_ngk_iridium_plugs", "Amazon Automotive", 53.95, 0.0, "Tomorrow • Free 1-Day", true, 22, "30-Day Free Returns", "https://www.amazon.com/s?k=NGK+ILKAR7B11", "Fastest Shipping"),
      SupplierOfferEntity("off_ngk_az", "part_ngk_iridium_plugs", "AutoZone", 63.96, 0.0, "Today • Store Pickup", true, 7, "90-Day Return", "https://www.autozone.com/searchresult?searchText=ILKAR7B11", "Same-Day Pickup"),

      // DENSO Ignition Coil
      SupplierOfferEntity("off_coil_rock", "part_denso_ignition_coil", "RockAuto", 52.79, 5.99, "2-4 Days • Ground", true, 19, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=673-1310", "Best Price"),
      SupplierOfferEntity("off_coil_napa", "part_denso_ignition_coil", "NAPA Auto Parts", 66.99, 0.0, "Today • Store Pickup", true, 5, "60-Day Return", "https://www.napaonline.com/en/search?text=673-1310", "Same-Day Pickup"),
      SupplierOfferEntity("off_coil_amz", "part_denso_ignition_coil", "Amazon Automotive", 61.50, 0.0, "Tomorrow • Free 1-Day", true, 11, "30-Day Free Returns", "https://www.amazon.com/s?k=DENSO+673-1310", ""),

      // Bilstein B6
      SupplierOfferEntity("off_bil_summit", "part_bilstein_b6_struts", "Summit Racing", 184.00, 0.0, "2 Days • Free Shipping", true, 10, "90-Day Guarantee", "https://www.summitracing.com/search?keyword=22-266477", "Best Price"),
      SupplierOfferEntity("off_bil_fcp", "part_bilstein_b6_struts", "FCP Euro", 189.50, 0.0, "2-3 Days • Free Shipping", true, 6, "Lifetime Replacement", "https://www.fcpeuro.com/Products?keywords=22-266477", "Authorized OEM"),
      SupplierOfferEntity("off_bil_rock", "part_bilstein_b6_struts", "RockAuto", 177.99, 12.99, "3-5 Days • Ground", true, 14, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=22-266477", ""),
      SupplierOfferEntity("off_bil_amz", "part_bilstein_b6_struts", "Amazon Automotive", 196.00, 0.0, "Tomorrow • Free 1-Day", true, 4, "30-Day Free Returns", "https://www.amazon.com/s?k=Bilstein+22-266477", "Fastest Shipping"),

      // KYB Strut-Plus
      SupplierOfferEntity("off_kyb_rock", "part_kyb_excelg_strut", "RockAuto", 124.79, 14.99, "3-5 Days • Ground", true, 16, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=SR4620", "Best Price"),
      SupplierOfferEntity("off_kyb_amz", "part_kyb_excelg_strut", "Amazon Automotive", 142.90, 0.0, "2 Days • Free Shipping", true, 9, "30-Day Free Returns", "https://www.amazon.com/s?k=KYB+SR4620", ""),
      SupplierOfferEntity("off_kyb_adv", "part_kyb_excelg_strut", "Advance Auto Parts", 159.99, 0.0, "Today • Store Pickup", true, 2, "45-Day Return", "https://shop.advanceautoparts.com/find/SR4620", "Same-Day Pickup"),

      // MOOG Sway Bar Link
      SupplierOfferEntity("off_moog_rock", "part_moog_swaybar_link", "RockAuto", 21.89, 4.99, "2-4 Days • Ground", true, 37, "30-Day Return", "https://www.rockauto.com/en/partsearch/?partnum=K750864", ""),
      SupplierOfferEntity("off_moog_amz", "part_moog_swaybar_link", "Amazon Automotive", 25.49, 0.0, "Tomorrow • Free 1-Day", true, 22, "30-Day Free Returns", "https://www.amazon.com/s?k=MOOG+K750864", "Best Price"),
      SupplierOfferEntity("off_moog_or", "part_moog_swaybar_link", "O'Reilly Auto Parts", 34.99, 0.0, "Today • Store Pickup", true, 6, "Limited Lifetime", "https://www.oreillyauto.com/search?q=K750864", "Same-Day Pickup"),

      // Optima YellowTop
      SupplierOfferEntity("off_opt_amz", "part_optima_yellowtop", "Amazon Automotive", 269.99, 0.0, "2 Days • Free Delivery", true, 12, "30-Day Free Returns", "https://www.amazon.com/s?k=Optima+D35+YellowTop", "Best Price"),
      SupplierOfferEntity("off_opt_az", "part_optima_yellowtop", "AutoZone", 289.99, 0.0, "Today • Free Store Install", true, 4, "3-Year Free Replacement", "https://www.autozone.com/searchresult?searchText=D35-925", "Same-Day Pickup"),
      SupplierOfferEntity("off_opt_adv", "part_optima_yellowtop", "Advance Auto Parts", 284.99, 0.0, "Today • Curbside Pickup", true, 3, "3-Year Warranty", "https://shop.advanceautoparts.com/find/D35-925", ""),

      // NOCO GB40
      SupplierOfferEntity("off_noco_amz", "part_noco_gb40_booster", "Amazon Automotive", 99.95, 0.0, "Tomorrow • Free 1-Day", true, 54, "30-Day Free Returns", "https://www.amazon.com/s?k=NOCO+GB40", "Best Price"),
      SupplierOfferEntity("off_noco_az", "part_noco_gb40_booster", "AutoZone", 119.99, 0.0, "Today • Store Pickup", true, 8, "90-Day Return", "https://www.autozone.com/searchresult?searchText=GB40", "Same-Day Pickup"),
      SupplierOfferEntity("off_noco_summit", "part_noco_gb40_booster", "Summit Racing", 104.95, 0.0, "2 Days • Free Shipping", true, 15, "90-Day Guarantee", "https://www.summitracing.com/search?keyword=NOCO+GB40", ""),

      // Philips LED Headlight
      SupplierOfferEntity("off_ph_amz", "part_philips_led_headlight", "Amazon Automotive", 109.99, 0.0, "ETA: Tomorrow • Free 1-Day", true, 26, "30-Day Free Returns", "https://www.amazon.com/s?k=Philips+Ultinon+Pro9000", "Best Price"),
      SupplierOfferEntity("off_ph_fcp", "part_philips_led_headlight", "FCP Euro", 119.00, 0.0, "ETA: 2 Days • Free Shipping", true, 11, "Lifetime Replacement", "https://www.fcpeuro.com/Products?keywords=11342U90CWX2", "Euro OEM"),
      SupplierOfferEntity("off_ph_napa", "part_philips_led_headlight", "NAPA Auto Parts", 129.99, 0.0, "ETA: Today 4 PM • Store Pickup", true, 4, "60-Day Return", "https://www.napaonline.com/en/search?text=11342U90CWX2", "Same-Day Pickup"),

      // Euro Zimmermann Brakes (Euro Specialists)
      SupplierOfferEntity("off_zim_fcp", "part_euro_zimmermann_brakes", "FCP Euro", 234.50, 0.0, "ETA: 2 Days • Free Shipping", true, 14, "Lifetime Replacement", "https://www.fcpeuro.com/Products?keywords=Zimmermann+34116860", "Euro Best Value"),
      SupplierOfferEntity("off_zim_ecs", "part_euro_zimmermann_brakes", "ECS Tuning", 248.95, 0.0, "ETA: 2-3 Days • Ground", true, 9, "60-Day Return", "https://www.ecstuning.com/Search/SiteSearch/Zimmermann/", "Euro Specialist"),
      SupplierOfferEntity("off_zim_pel", "part_euro_zimmermann_brakes", "Pelican Parts", 239.00, 12.95, "ETA: 3-4 Days • Express", true, 6, "30-Day Return", "https://www.pelicanparts.com/search/?q=Zimmermann", ""),
      SupplierOfferEntity("off_zim_rme", "part_euro_zimmermann_brakes", "RM European", 229.00, 9.99, "ETA: 3 Days • Priority", true, 8, "30-Day Return", "https://www.rmeuropean.com/search.aspx?keyword=Zimmermann", "Lowest Subtotal"),

      // Salvage Camry Engine (Asian + Salvage Yards)
      SupplierOfferEntity("off_eng_cam_lkq", "part_salvage_camry_engine", "LKQ Pick Your Part", 1895.00, 145.00, "ETA: 3-5 Business Days • Freight", true, 3, "6-Month Yard Warranty", "https://www.lkqonline.com/search?q=A25A-FKS", "Tested Salvage"),
      SupplierOfferEntity("off_eng_cam_cp", "part_salvage_camry_engine", "Car-Part Salvage Network", 1740.00, 185.00, "ETA: 4-6 Business Days • Liftgate", true, 5, "90-Day Exchange", "https://www.car-part.com/", "Best Price"),
      SupplierOfferEntity("off_eng_cam_hol", "part_salvage_camry_engine", "Hollander Yard Express", 1980.00, 0.0, "ETA: 2-3 Days • Local Yard Transfer", true, 2, "6-Month Warranty", "https://www.hollanderparts.com/", "Fastest ETA"),
      SupplierOfferEntity("off_eng_cam_asian", "part_salvage_camry_engine", "AsianOEM Direct", 2290.00, 0.0, "ETA: 3-4 Days • Crate Freight", true, 2, "1-Year Warranty", "https://www.toyotapartsdeal.com/", "Asian Specialist"),

      // Salvage F-150 Engine (Domestic + Salvage Yards)
      SupplierOfferEntity("off_eng_f150_hol", "part_salvage_f150_engine", "Hollander Yard Express", 3250.00, 195.00, "ETA: 3-5 Business Days • Pallet Freight", true, 2, "1-Year Warranty", "https://www.hollanderparts.com/", "Tested Salvage"),
      SupplierOfferEntity("off_eng_f150_lkq", "part_salvage_f150_engine", "LKQ Pick Your Part", 3120.00, 220.00, "ETA: 4-6 Days • Liftgate Delivery", true, 4, "6-Month Warranty", "https://www.lkqonline.com/search?q=3.5+EcoBoost", "Best Price"),
      SupplierOfferEntity("off_eng_f150_jegs", "part_salvage_f150_engine", "JEGS High Performance", 3899.00, 0.0, "ETA: 2-4 Days • Free Freight", true, 3, "3-Year Crate Warranty", "https://www.jegs.com/", "Domestic Specialist"),
      SupplierOfferEntity("off_eng_f150_sum", "part_salvage_f150_engine", "Summit Racing", 3950.00, 0.0, "ETA: 2-3 Days • Free Freight", true, 2, "3-Year Warranty", "https://www.summitracing.com/", "Fastest ETA"),

      // Salvage Civic Engine (Asian + Salvage Yards)
      SupplierOfferEntity("off_eng_civ_cp", "part_salvage_civic_engine", "Car-Part Salvage Network", 1620.00, 140.00, "ETA: 3-5 Days • Commercial Freight", true, 4, "90-Day Exchange", "https://www.car-part.com/", "Best Price"),
      SupplierOfferEntity("off_eng_civ_lkq", "part_salvage_civic_engine", "LKQ Pick Your Part", 1745.00, 95.00, "ETA: Tomorrow 2 PM • Local Yard Pull", true, 2, "6-Month Warranty", "https://www.lkqonline.com/search?q=L15B7", "Fastest ETA"),
      SupplierOfferEntity("off_eng_civ_asn", "part_salvage_civic_engine", "AsianOEM Direct", 1995.00, 0.0, "ETA: 3-4 Days • Free Freight", true, 3, "1-Year Warranty", "https://www.hondapartsnow.com/", "Asian Specialist"),

      // Salvage BMW Engine (Euro + Salvage Yards)
      SupplierOfferEntity("off_eng_bmw_lkq", "part_salvage_bmw_engine", "LKQ Pick Your Part", 3480.00, 190.00, "ETA: 4-6 Business Days • Freight", true, 2, "6-Month Warranty", "https://www.lkqonline.com/search?q=B46", "Best Price"),
      SupplierOfferEntity("off_eng_bmw_fcp", "part_salvage_bmw_engine", "FCP Euro", 4150.00, 0.0, "ETA: 3 Days • Free Crate Freight", true, 1, "Lifetime Replacement", "https://www.fcpeuro.com/", "Euro Specialist"),
      SupplierOfferEntity("off_eng_bmw_ecs", "part_salvage_bmw_engine", "ECS Tuning", 4290.00, 0.0, "ETA: 3-5 Days • Free Freight", true, 2, "2-Year Euro Warranty", "https://www.ecstuning.com/", ""),

      // Salvage Camry Trans (Asian + Salvage)
      SupplierOfferEntity("off_tr_cam_lkq", "part_salvage_camry_trans", "LKQ Pick Your Part", 1180.00, 110.00, "ETA: 2-4 Business Days • Freight", true, 4, "6-Month Warranty", "https://www.lkqonline.com/search?q=UB80E", "Best Price"),
      SupplierOfferEntity("off_tr_cam_hol", "part_salvage_camry_trans", "Hollander Yard Express", 1295.00, 65.00, "ETA: Tomorrow • Regional Yard Transfer", true, 3, "6-Month Warranty", "https://www.hollanderparts.com/", "Fastest ETA"),
      SupplierOfferEntity("off_tr_cam_asn", "part_salvage_camry_trans", "AsianOEM Direct", 1590.00, 0.0, "ETA: 3-5 Days • Free Freight", true, 2, "1-Year Warranty", "https://www.toyotapartsdeal.com/", "Asian Specialist"),

      // Salvage F-150 Trans (Domestic + Salvage)
      SupplierOfferEntity("off_tr_f150_cp", "part_salvage_f150_trans", "Car-Part Salvage Network", 1850.00, 150.00, "ETA: 3-5 Days • Liftgate Freight", true, 5, "6-Month Warranty", "https://www.car-part.com/", "Best Price"),
      SupplierOfferEntity("off_tr_f150_jegs", "part_salvage_f150_trans", "JEGS High Performance", 2499.00, 0.0, "ETA: 2-3 Days • Free Freight", true, 3, "3-Year Warranty", "https://www.jegs.com/", "Domestic Specialist"),
      SupplierOfferEntity("off_tr_f150_az", "part_salvage_f150_trans", "AutoZone", 2649.00, 0.0, "ETA: Today 5 PM • Store Hub Transfer", true, 2, "3-Year Unlimited Mi", "https://www.autozone.com/", "Same-Day Hub"),

      // Salvage BMW Trans (Euro + Salvage)
      SupplierOfferEntity("off_tr_bmw_hol", "part_salvage_bmw_trans", "Hollander Yard Express", 1590.00, 125.00, "ETA: 3-4 Business Days • Freight", true, 2, "6-Month Warranty", "https://www.hollanderparts.com/", "Best Price"),
      SupplierOfferEntity("off_tr_bmw_rme", "part_salvage_bmw_trans", "RM European", 1890.00, 0.0, "ETA: 2-4 Days • Free Freight", true, 2, "1-Year Warranty", "https://www.rmeuropean.com/", "Euro Specialist"),
      SupplierOfferEntity("off_tr_bmw_fcp", "part_salvage_bmw_trans", "FCP Euro", 2150.00, 0.0, "ETA: 2 Days • Free Crate Shipping", true, 1, "Lifetime Replacement", "https://www.fcpeuro.com/", "Fastest ETA"),

      // Salvage Headlight OEM
      SupplierOfferEntity("off_shl_lkq", "part_salvage_headlight_oem", "LKQ Pick Your Part", 215.00, 18.00, "ETA: 2 Days • Ground", true, 9, "90-Day Return", "https://www.lkqonline.com/", "Best Price"),
      SupplierOfferEntity("off_shl_cp", "part_salvage_headlight_oem", "Car-Part Salvage Network", 229.00, 0.0, "ETA: Today • Local Yard Pickup", true, 6, "90-Day Exchange", "https://www.car-part.com/", "Same-Day Pickup"),
      SupplierOfferEntity("off_shl_fcp", "part_salvage_headlight_oem", "FCP Euro", 385.00, 0.0, "ETA: Tomorrow • Free 1-Day", true, 4, "Lifetime Replacement", "https://www.fcpeuro.com/", "Euro OEM"),

      // Salvage Alternator OEM
      SupplierOfferEntity("off_salt_cp", "part_salvage_alternator_oem", "Car-Part Salvage Network", 84.00, 12.00, "ETA: 2-3 Days • Ground", true, 14, "6-Month Warranty", "https://www.car-part.com/", "Best Price"),
      SupplierOfferEntity("off_salt_or", "part_salvage_alternator_oem", "O'Reilly Auto Parts", 129.99, 0.0, "ETA: Today in 1 Hr • Store Pickup", true, 5, "Limited Lifetime", "https://www.oreillyauto.com/", "Same-Day Pickup"),
      SupplierOfferEntity("off_salt_pel", "part_salvage_alternator_oem", "Pelican Parts", 148.00, 0.0, "ETA: 2 Days • Free Shipping", true, 7, "2-Year Euro Warranty", "https://www.pelicanparts.com/", "Euro Specialist"),
      SupplierOfferEntity("off_salt_napa", "part_salvage_alternator_oem", "NAPA Auto Parts", 139.00, 0.0, "ETA: Today 3 PM • Curbside Pickup", true, 4, "3-Year Warranty", "https://www.napaonline.com/", ""),

      // Tires: Michelin Defender 2
      SupplierOfferEntity("off_def2_tr", "part_michelin_defender2", "Tire Rack", 218.99, 0.0, "ETA: 1-2 Days • Free Road Hazard & Delivery", true, 24, "60-Day Test Drive", "https://www.tirerack.com/tires/michelin-defender-2", "Best Value"),
      SupplierOfferEntity("off_def2_dt", "part_michelin_defender2", "Discount Tire", 224.00, 0.0, "ETA: Today 4 PM • Store Install Available", true, 16, "Free Rotations & Flat Repair", "https://www.discounttire.com/buy-tires/michelin-defender2", "Same-Day Install"),
      SupplierOfferEntity("off_def2_st", "part_michelin_defender2", "SimpleTire", 209.96, 12.00, "ETA: 2-3 Days • Direct to Installer", true, 30, "30-Day Return", "https://simpletire.com/brands/michelin-tires/defender-2", "Lowest Tire Price"),
      SupplierOfferEntity("off_def2_costco", "part_michelin_defender2", "Costco Tire Center", 214.99, 0.0, "ETA: 2-4 Days • Includes Nitrogen & Balance", true, 12, "5-Year Road Hazard", "https://tires.costco.com/", "Member Bundle"),

      // Tires: Michelin Pilot Sport 4S
      SupplierOfferEntity("off_ps4s_tr", "part_michelin_ps4s", "Tire Rack", 268.50, 0.0, "ETA: Tomorrow • Free Shipping to Installer", true, 18, "2-Year Road Hazard", "https://www.tirerack.com/tires/michelin-pilot-sport-4s", "Fastest ETA"),
      SupplierOfferEntity("off_ps4s_dt", "part_michelin_ps4s", "Discount Tire", 275.00, 0.0, "ETA: 2 Days • Local Bay Appointment", true, 10, "Price Match Guarantee", "https://www.discounttire.com/buy-tires/michelin-pilot-sport-4s", "Install Included"),
      SupplierOfferEntity("off_ps4s_tb", "part_michelin_ps4s", "TireBuyer", 259.99, 0.0, "ETA: 1-3 Days • Free Shop Delivery", true, 14, "45-Day Test Drive", "https://www.tirebuyer.com/", "Best Price"),

      // Tires: BFGoodrich All-Terrain T/A KO2
      SupplierOfferEntity("off_ko2_dt", "part_bfg_ko2_at", "Discount Tire", 312.00, 0.0, "ETA: Today • Same-Day Bay Mount", true, 12, "Free Balancing & Rotation", "https://www.discounttire.com/buy-tires/bfgoodrich-all-terrain-t-a-ko2", "Same-Day Install"),
      SupplierOfferEntity("off_ko2_tr", "part_bfg_ko2_at", "Tire Rack", 304.99, 0.0, "ETA: 1-2 Days • Free Shipping", true, 20, "Free Road Hazard", "https://www.tirerack.com/tires/bfgoodrich-all-terrain-t-a-ko2", "Best Price"),
      SupplierOfferEntity("off_ko2_st", "part_bfg_ko2_at", "SimpleTire", 298.50, 14.00, "ETA: 2-4 Days • Local Shop Drop-Ship", true, 15, "30-Day Return", "https://simpletire.com/brands/bfgoodrich-tires/all-terrain-t-a-ko2", ""),
      SupplierOfferEntity("off_ko2_amz", "part_bfg_ko2_at", "Amazon Automotive", 319.00, 0.0, "ETA: 2 Days • Free Prime Delivery", true, 8, "30-Day Free Returns", "https://www.amazon.com/s?k=BFGoodrich+KO2+275+65R18", ""),

      // Tires: Continental ExtremeContact DWS06 Plus
      SupplierOfferEntity("off_dws_tr", "part_continental_dws06", "Tire Rack", 188.99, 0.0, "ETA: Tomorrow • Free 1-2 Day Delivery", true, 28, "1-Year Road Hazard", "https://www.tirerack.com/tires/continental-extremecontact-dws-06-plus", "Best Value"),
      SupplierOfferEntity("off_dws_tb", "part_continental_dws06", "TireBuyer", 184.50, 0.0, "ETA: 2 Days • Free Local Shop Delivery", true, 19, "60-Day Continental Trial", "https://www.tirebuyer.com/", "Best Price"),
      SupplierOfferEntity("off_dws_dt", "part_continental_dws06", "Discount Tire", 193.00, 0.0, "ETA: Today 5 PM • Local Mount & Balance", true, 11, "Free Flat Repair", "https://www.discounttire.com/", "Same-Day Install"),
      SupplierOfferEntity("off_dws_costco", "part_continental_dws06", "Costco Tire Center", 189.99, 0.0, "ETA: 2-3 Days • Member Mount & Balance", true, 9, "5-Year Road Hazard", "https://tires.costco.com/", "Member Bundle"),
    )

  val reviews: List<ReviewEntity> =
    listOf(
      ReviewEntity(0, "part_akebono_pads_camry", "Marcus T.", "2021 Toyota Camry SE", 5, "Zero brake dust and silent stops", "Installed these at 42k miles. Bite feels identical to factory Toyota pads, wheels stay spotless after 3 weeks of commuting, and stainless clips fit with zero filing.", true, 42, "14,000 mi", 1760000000000L),
      ReviewEntity(0, "part_akebono_pads_camry", "Elena R.", "2020 Toyota Camry XLE", 5, "Best daily driver pads you can buy", "Replaced squeaky dealer pads with Akebono ProACT. Pedal modulation is linear and completely quiet even in wet morning stops.", true, 29, "22,000 mi", 1759000000000L),
      ReviewEntity(0, "part_akebono_pads_camry", "Devon K.", "2022 Toyota RAV4", 5, "Worth every penny over budget pads", "Checked prices across 4 suppliers and grabbed them on sale. Fitment was spot-on.", true, 18, "9,500 mi", 1758000000000L),
      ReviewEntity(0, "part_akebono_pads_camry", "Samir P.", "2021 Hyundai Tucson SEL", 4, "Very clean and smooth", "Slightly softer initial bite when freezing cold, but warms up in two stops and never squeals.", true, 11, "6,200 mi", 1757000000000L),

      ReviewEntity(0, "part_powerstop_z23_kit", "Carlos M.", "2021 Toyota Camry SE", 5, "Huge upgrade over warped stock rotors", "Mountain descents used to make my steering wheel shake. After bedding in the Z23 kit, stopping is dead smooth and rotor hats show zero rust.", true, 37, "11,000 mi", 1760500000000L),
      ReviewEntity(0, "part_powerstop_z23_kit", "Hannah L.", "2019 Honda Civic EX", 5, "Everything included in one box", "Rotors, pads, clips, and ceramic lube all arrived together. Took under 90 minutes in my driveway.", true, 24, "15,500 mi", 1759500000000L),
      ReviewEntity(0, "part_powerstop_z23_kit", "Trevor W.", "2022 Subaru Outback", 4, "Great stopping power, minor slot hum", "Noticeable confidence boost on wet highway ramps. You hear a faint whir under hard braking from the slots, which is normal.", true, 14, "8,000 mi", 1758500000000L),

      ReviewEntity(0, "part_bosch_quietcast_pads", "Greg N.", "2019 Toyota Camry LE", 4, "Solid budget OE replacement", "Not as dust-free as Akebono, but for under $45 it stops reliably and includes the molded shim.", true, 19, "12,000 mi", 1756000000000L),
      ReviewEntity(0, "part_bosch_quietcast_pads", "Priya S.", "2020 Honda Civic", 4, "Good value daily pad", "Easy install, quiet after proper bed-in.", true, 9, "7,000 mi", 1755000000000L),
      ReviewEntity(0, "part_bosch_quietcast_pads", "Jake D.", "2018 Toyota Camry", 3, "Okay, a bit dusty", "Stops fine, just have to wash front rims more often.", true, 5, "5,400 mi", 1754000000000L),

      ReviewEntity(0, "part_brembo_rotor_f150", "Colton B.", "2019 Ford F-150 XLT", 5, "No warping while towing 7,500 lbs", "UV coating actually keeps the rotor hats looking factory silver after winter road salt. Zero pulsation towing my boat.", true, 48, "19,000 mi", 1760200000000L),
      ReviewEntity(0, "part_brembo_rotor_f150", "Ray H.", "2020 Chevy Silverado 1500", 5, "Thick casting, balanced out of the box", "Heavy-duty feel and noticeably less heat fade on steep grades.", true, 21, "13,000 mi", 1759200000000L),
      ReviewEntity(0, "part_brembo_rotor_f150", "Nina V.", "2021 Jeep Wrangler Rubicon", 5, "Handles 35-inch tires effortlessly", "Paired with ceramic pads and braking distance improved right away.", true, 16, "10,200 mi", 1758200000000L),

      ReviewEntity(0, "part_mobil1_oil_filter", "Alex G.", "2021 Toyota Camry SE", 5, "Heavy canister & crisp seal", "Never leaks around the O-ring and oil stays amber way longer between 7,500-mile changes.", true, 53, "30,000 mi", 1760400000000L),
      ReviewEntity(0, "part_mobil1_oil_filter", "Jordan F.", "2020 Honda Civic EX", 5, "No cold-start rattle", "The silicone anti-drainback valve keeps oil pressure instant on freezing mornings.", true, 31, "24,000 mi", 1759400000000L),
      ReviewEntity(0, "part_mobil1_oil_filter", "Mei C.", "2022 Subaru Outback", 5, "Top-mount fit is perfect", "Easy to torque by hand plus 3/4 turn. Best price per quality.", true, 17, "12,000 mi", 1758400000000L),

      ReviewEntity(0, "part_wix_xp_filter", "Derek O.", "2019 Ford F-150 EcoBoost", 5, "Built for twin-turbo oil temps", "Cut one open at 8k miles—pleats were rock solid with zero collapse.", true, 34, "25,000 mi", 1760100000000L),
      ReviewEntity(0, "part_wix_xp_filter", "Liam K.", "2020 BMW 330i", 5, "Great synthetic media", "Fits cleanly and handles high RPM oil flow without bypass chatter.", true, 15, "9,000 mi", 1759100000000L),

      ReviewEntity(0, "part_kn_air_filter", "Tyler R.", "2021 Toyota Camry", 4, "Noticeable induction sound & washable", "Saved buying 4 paper filters already. Easy 2-minute drop-in.", true, 22, "35,000 mi", 1758900000000L),
      ReviewEntity(0, "part_kn_air_filter", "Chris P.", "2020 Honda Civic", 5, "Crisper throttle tip-in", "Turbo spools a hair quicker and cleanup kit takes 15 minutes once a year.", true, 18, "21,000 mi", 1757900000000L),

      ReviewEntity(0, "part_denso_cabin_filter", "Rachel T.", "2021 Toyota Camry SE", 5, "Blocks diesel fumes immediately", "Way thicker carbon layer than generic store brands for under $20.", true, 26, "10,000 mi", 1760300000000L),
      ReviewEntity(0, "part_denso_cabin_filter", "Kevin Z.", "2022 Subaru Outback", 5, "Exact OEM match", "Snapped right into the cabin tray behind the glovebox in 3 minutes.", true, 13, "8,500 mi", 1759300000000L),

      ReviewEntity(0, "part_ngk_iridium_plugs", "Omar A.", "2021 Toyota Camry", 5, "Smoothed out 70k-mile rough idle", "Gaps were all dead-on 0.044 out of the box. MPG jumped 1.8 mpg on my highway commute.", true, 44, "16,000 mi", 1760600000000L),
      ReviewEntity(0, "part_ngk_iridium_plugs", "Brianna J.", "2020 Honda Civic EX", 5, "Genuine NGK, no misfires", "Direct OEM quality. Starts instantly in sub-zero weather.", true, 27, "14,000 mi", 1759600000000L),
      ReviewEntity(0, "part_ngk_iridium_plugs", "Lucas V.", "2020 BMW 330i", 5, "Clean burn under boost", "Zero hesitation above 4,500 RPM.", true, 19, "11,000 mi", 1758600000000L),

      ReviewEntity(0, "part_denso_ignition_coil", "Shawn E.", "2019 Ford F-150", 5, "Fixed P0304 cylinder misfire", "Swapped all coils with DENSO at 95k miles. Truck runs like day one.", true, 25, "18,000 mi", 1759800000000L),
      ReviewEntity(0, "part_denso_ignition_coil", "Paula M.", "2021 Jeep Wrangler", 4, "OEM plug fit, zero check-engine lights", "Boot seals tightly against moisture.", true, 12, "9,000 mi", 1758800000000L),

      ReviewEntity(0, "part_bilstein_b6_struts", "Nathan L.", "2019 Ford F-150 XLT", 5, "Transformed rear axle hop", "No more bouncy bed over expansion joints. Best suspension upgrade under $400.", true, 61, "28,000 mi", 1760700000000L),
      ReviewEntity(0, "part_bilstein_b6_struts", "Victor G.", "2020 BMW 330i", 5, "Tight body control without harshness", "Soaks up potholes while keeping flat cornering.", true, 33, "17,000 mi", 1759700000000L),
      ReviewEntity(0, "part_bilstein_b6_struts", "Hannah K.", "2021 Toyota Camry SE", 5, "Planting confidence at highway speeds", "Eliminated floatiness over bridge dips.", true, 20, "12,000 mi", 1758700000000L),

      ReviewEntity(0, "part_kyb_excelg_strut", "Andre W.", "2020 Honda Civic", 5, "Safe DIY install without spring compressor", "Pre-assembled mount & spring saved me 2 hours per corner. Ride height is factory fresh.", true, 28, "15,000 mi", 1759900000000L),
      ReviewEntity(0, "part_kyb_excelg_strut", "Diane B.", "2022 Subaru Outback", 4, "Quiet over speed bumps", "Aligned cleanly right after install.", true, 11, "7,500 mi", 1758300000000L),

      ReviewEntity(0, "part_moog_swaybar_link", "Tony C.", "2018 Chevy Silverado 1500", 5, "Stopped front-end rattle immediately", "Wrench flats on the stud make tightening effortless. Love the grease zerk.", true, 35, "20,000 mi", 1760050000000L),
      ReviewEntity(0, "part_moog_swaybar_link", "Sara M.", "2021 Toyota Camry", 4, "Much beefier than factory plastic link", "Solid steel housing.", true, 14, "9,000 mi", 1758050000000L),

      ReviewEntity(0, "part_optima_yellowtop", "Logan P.", "2021 Jeep Wrangler", 5, "Cranks fast after running camp fridge all weekend", "Zero voltage sag even in 10°F mornings.", true, 39, "24 months", 1760150000000L),
      ReviewEntity(0, "part_optima_yellowtop", "Mia R.", "2022 Subaru Outback", 5, "Fits battery tray cleanly", "Solved start-stop hesitation issues.", true, 17, "14 months", 1759150000000L),

      ReviewEntity(0, "part_noco_gb40_booster", "Ben S.", "Universal", 5, "Saved me twice in airport parking", "Holds a charge for 6 months in the trunk and jumped a dead V8 truck on the first crank.", true, 94, "2 years owned", 1760800000000L),
      ReviewEntity(0, "part_noco_gb40_booster", "Kaitlyn H.", "Universal", 5, "Foolproof clamps, bright flashlight", "Even if you touch clamps backward, it won't spark. Must-have emergency kit item.", true, 52, "18 months", 1759850000000L),

      ReviewEntity(0, "part_philips_led_headlight", "Evan D.", "Universal", 5, "Sharp beam cutoff, doesn't blind oncoming traffic", "Unlike cheap Amazon LEDs, these focus cleanly in projector housings and stay cool.", true, 46, "14 months", 1760250000000L),
      ReviewEntity(0, "part_philips_led_headlight", "Olivia N.", "Universal", 4, "Crisp 5800K visibility in rain", "Massive upgrade over dim halogens.", true, 19, "8 months", 1759250000000L),

      ReviewEntity(0, "part_euro_zimmermann_brakes", "Henrik M.", "2020 BMW 330i", 5, "Identical to factory BMW brakes without dealer markup", "Coated rotor hats stay silver through winter and Textar pads make minimal dust.", true, 32, "16,000 mi", 1760900000000L),
      ReviewEntity(0, "part_euro_zimmermann_brakes", "Claire V.", "2021 Volkswagen GTI", 5, "FCP lifetime guarantee sealed the deal", "Zero vibration under hard braking.", true, 19, "11,000 mi", 1759900000000L),

      ReviewEntity(0, "part_salvage_camry_engine", "Andre B.", "2019 Toyota Camry SE", 5, "Clean 41k-mile pull arrived on day 4", "Pallet arrived with liftgate right to my shop. Compression was 185 PSI across all cylinders and fired right up.", true, 28, "12,000 mi", 1761000000000L),
      ReviewEntity(0, "part_salvage_f150_engine", "Travis W.", "2019 Ford F-150 XLT", 5, "Saved $4,200 over dealership long block", "Hollander ETA was spot-on at 4 days. Turbos spun freely with zero shaft play.", true, 36, "18,000 mi", 1761100000000L),
      ReviewEntity(0, "part_salvage_civic_engine", "Kenji S.", "2020 Honda Civic EX", 5, "Low-mile yard pull runs like factory", "Picked up from LKQ yard the next afternoon. Cleanest valve train I've seen on a used motor.", true, 22, "9,500 mi", 1761200000000L),
      ReviewEntity(0, "part_salvage_bmw_engine", "Stefan L.", "2020 BMW 330i", 5, "Euro salvage engine passed leak-down 100%", "Timing chain guides looked brand new at 38k miles.", true, 17, "8,000 mi", 1761300000000L),

      ReviewEntity(0, "part_salvage_camry_trans", "Monica R.", "2020 Toyota Camry", 5, "Smooth shifts & accurate ETA", "Arrived in 2 days via regional yard transfer. Zero flare between 2nd and 3rd gear.", true, 24, "14,000 mi", 1761400000000L),
      ReviewEntity(0, "part_salvage_f150_trans", "Dustin H.", "2019 Ford F-150", 4, "Solid 10R80 replacement", "Swapped converter seal before install and transmission shifts crisply under tow load.", true, 19, "11,000 mi", 1761500000000L),
      ReviewEntity(0, "part_salvage_bmw_trans", "Lukas P.", "2020 BMW 330i", 5, "ZF 8HP50 coded smoothly", "Mechatronics matched cleanly after dealer ISTA reset.", true, 15, "7,500 mi", 1761600000000L),

      ReviewEntity(0, "part_salvage_headlight_oem", "Rachel K.", "2021 Toyota Camry SE", 5, "OEM factory beam for 1/3 dealer cost", "All mounting tabs intact and zero haze on the lens.", true, 31, "1 year installed", 1761700000000L),
      ReviewEntity(0, "part_salvage_alternator_oem", "Jorge M.", "2019 Ford F-150", 5, "Original OEM regulator beats cheap reman", "Holds steady 14.3V with AC and lights on.", true, 27, "16,000 mi", 1761800000000L),

      ReviewEntity(0, "part_michelin_defender2", "Claire H.", "2021 Toyota Camry SE", 5, "Whisper quiet & unstoppable in heavy rain", "Put 18,000 miles on these already and tread barely looks touched. Tire Rack shipped to my local shop next day.", true, 54, "18,000 mi", 1761900000000L),
      ReviewEntity(0, "part_michelin_defender2", "Paul D.", "2022 Subaru Outback", 5, "Smooth highway ride, great snow traction", "Replaced loud factory tires and cabin noise dropped immediately.", true, 31, "14,500 mi", 1762000000000L),

      ReviewEntity(0, "part_michelin_ps4s", "Marco S.", "2020 BMW 330i", 5, "Night-and-day steering precision", "Zero hydroplaning at highway speed and tremendous cornering grip on canyon roads.", true, 49, "11,200 mi", 1762100000000L),
      ReviewEntity(0, "part_michelin_ps4s", "Devon L.", "2021 Volkswagen GTI", 5, "Best summer performance tire for hot hatches", "Balanced easily at Discount Tire with minimal wheel weights.", true, 27, "9,000 mi", 1762200000000L),

      ReviewEntity(0, "part_bfg_ko2_at", "Garrett T.", "2019 Ford F-150 XLT", 5, "55k miles on my last set of KO2s", "Tows my camper cleanly, eats up muddy job sites, and handles snow storms with 3PMSF confidence.", true, 68, "29,000 mi", 1762300000000L),
      ReviewEntity(0, "part_bfg_ko2_at", "Amber W.", "2021 Jeep Wrangler Rubicon", 5, "Zero sidewall punctures on sharp shale trails", "Quiet enough for daily commuting yet unstoppable off-road.", true, 39, "19,000 mi", 1762400000000L),

      ReviewEntity(0, "part_continental_dws06", "Noah K.", "2021 Volkswagen GTI", 5, "Best all-season sporty tire value", "Outperforms tires costing $60 more per corner in wet braking and light snow.", true, 43, "15,000 mi", 1762500000000L),
      ReviewEntity(0, "part_continental_dws06", "Jenna P.", "2020 BMW 330i", 5, "Saved $220 on TireBuyer with fast shop delivery", "D-W-S tread depth letters make wear checks effortless.", true, 25, "12,500 mi", 1762600000000L),
    )
}
