package com.shi.purchase.constant;

public interface BancsConstant {

	public String ZERO_STRING_0 = "0";
	public int ZERO_INT_0 = 0;
	public String I = "I"; // intiated
	public String SUCCESS = "SUCCESS";
	public String FAIL = "FAIL";
	public String ErrDescription = "Success";
	public String Unpaid = "unpaid";
	public String SO = "SO";
	public String SP = "SP";
	public String EARNING = "EARNING";
	public String RG1 = "RG_1";
	public String GROUPI = "GROUPI";
	public String RG2 = "RG_2";
	public String GROUPII = "GROUPII";
	public String RG3 = "RG_3";
	public String GROUPIII = "GROUPIII";
	public String HFHOSTD6 = "HFHOSTD6";
	public String OUTPIND1 = "OUTPIND1";
	public String AACCIND2 = "AACCIND2";
	public String HOSPCASHPA = "HOSPCASHPA";
	public String HWCISTD1 = "HWCISTD1";
	public String HSSPIND4 = "HSSPIND4";
	public String HSSPFLT4 = "HSSPFLT4";
	public String x = "HCRCIND3";
	public String HCSHIND1 = "HCSHIND1";
	public String HCRCIND3 = "HCRCIND3";
	public String HCIMIND1 = "HCIMIND1";

	// Common
	public String NO = "NO";
	public String N = "N";
	public String YES = "YES";
	public String Y = "Y";

	// Root
	public String PAYMENT_MODE_C = "C";
	public String POLICYDURATION_G = "G";

	// proposerDetails
	public String POLICY_HOL = "POLICY-HOL";
	public String TYPE_OF_PARTY_I = "I";
	public String NATIONALITY = "13";

	// proposerDetails.partyProperty.simpleProperty
	public String PARTY_PAYMENT_MODE = "Party Payment Method";
	public String SOCIAL_SECTOR_CODE = "Social Sector Code";
	public String ADHAR_ENROLL = "AADHAAR-Enrollment number";
	public String EIA_CREID_REQUIRED = "eIA Credit Required";
	public String EIA_AVIALBLIE = "eIA Available";
	public String EIA_WHEN_LINKED = "eIA when linked";
	public String EIA_STATUS = "eIA Status";
	public String LEGACY_PRTY_CODE = "Legacy Party Code";
	public String INSUREANCE_REPO_CODE = "Insurance Repository Code";
	public String ASHA_WORKERS = "ASHA Workers";
	public String MGNREGA_WORK = "MGNREGA Workers";
	public String PAN = "PAN";
	public String EIA_REQUIRED = "eIA Required";
	// proposerDetails.partyProperty.simpleProperty value
	public String NEFT = "NEFT";
	public String DD = "DD";

	// proposerDetails.partyProperty.multiSetProperty
	public String BANK_DETAILS = "Bank Details";
	public String NAME_AS_PER_BANK_AC = "Name as per Bank AC";
	public String BANK_NAME = "Bank Name";
	public String BRANCH_NAME = "Branch Name";
	public String ACCOUNT_TYPE = "Account Type";
	public String BANK_ACC_NO = "Bank Account Number";
	public String IFSC_CODE = "IFSC Code";
	public String MICR_CODE = "MICR Code";
	public String START_DATE = "Start Date";
	public String PREFERENCE = "Preference";
	// proposerDetails.partyProperty.multiSetProperty key
	public String PRIMARY = "PRIMARY";

	// proposerDetails.partyAddress
	public String ADDRESS_PREMENT = "Permanent";
	public String ADDRESS_OFFICE = "Office Address";

	// policyProperty.simpleProperty
	public String TYPE_PROPOSAL = "Type of Proposal";
	public String MODE_OF_BUSINESS = "Mode of Business";
	public String PROSOAL_FROM_DATE = "Proposal Form Date";
	public String Proposal_Received_Date = "Proposal Received Date";
	public String POLICY_HOLDER_ALSO_MEMBER = "Policy Holder also a Member";
	public String SUM_INS_BASIC = "Sum Insured Basis";
	public String FLOAT_SUM_INS = "Floater Sum Insured";
	public String FAMILY_SIZE = "Family Size";
	public String FAMILY_SCHEME = "Family Scheme";
	public String PLAN_TYPE = "Plan Type";
	public String PLAN = "Plan";
	public String SECTION_I = "Section I Opted";
	public String SECTION_II = "Section II Opted";
	public String WHETHER_DED_OPTED_FOLATER = "Whether Deductible Opted Floater";
	public String DEDUCTIBLE_AMOUNT_FLOATER = "Deductible Amount Floater";
	public String AGRREGAGTE_DEDUCTION = "Aggregate Deductible Amount";
	public String DECALRED_BY = "I hereby give my consent to receive policy documents in any electronic form from Star Health \u0026 Allied Insurance Company Limited";
	// policyProperty.simpleProperty value
	public String FR = "FR";
	public String ONLINE = "ONLINE";

	// policyProperty.multiSetProperty
	public String NOMINEE_DETAIL = "Nominee Detail";
	// policyProperty.multiSetProperty.multiSetDetail
	public String UQE_NMBER = "Unique Number";
	public String Nominee_Name = "Nominee Name";
	public String DOB = "Date of Birth";
	public String AGE = "Age";
	public String NOMINEE_PRECNTAGE = "Nominee %";
	public String APPOINTEE_NAME = "Appointee Name";
	public String APPOINTEE_AGE = "Appointee Age";
	public String APPONITE_REALATION_SHIP = "Appointee relationship";

	// policyRelations
	public String BRANCH = "BRANCH";
	public String BROKER = "BROKER";

	// RiskDetail
	public String MEMBER = "MEMBER";

	// RiskDetail.riskProperty.simpleProperty
	public String INDIVIDUAL = "INDIVIDUAL";
	public String FLOATER = "FLOATER";

	public String SUM_INSURED = "Sum Insured";
	public String SUM_INSURED_TABLE_A = "Sum Insured Table A";
	public String SUM_INSURED_TABLE_B = "Sum Insured Table B";
	public String SUM_INSURED_TABLE_C = "Sum Insured Table C";
	// public String MEMBER_PLAN = "Member Plan";
	public String DEFINED_LIMIT_DEDUCTIBLE = "Defined Limit/Deductible";
	public String PRE_EXISTING_DISABLITY = "Pre-existing disability";
	public String PRE_EXISTING_DISABILITY_DETAILS="Pre-Existing disability details";
	public String EXTRA_PRODUCT_SECTION_I = "Extra Protect Section I Opted";
	public String EXTRA_PRODUCT_SECTION_II = "Extra Protect Section II Opted";
	public String EXTRA_PRODUCT_DEDUCTIBLE_AMOUN = "Extra Protect Aggregate Deductible Amount";
	public String WHETHER_DEDUCTIBLE_OPTED = "Whether Deductible Opted";
	public String DEDUCTIBLE_AMOUNT_INDI = "Deductible Amount Individual";
	public String GROUPINSURED = "Risk Group of Insured";
	public String HOSPITAL_CASH_COVERED = "Hospital Cash Covered";
	public String PATIENT_CARE_COVERED = "Patient Care Covered";
	public String Buy_Back_PED = "Buy Back PED";
	public String PED_PROPOSAL = "PED As per Proposal";
	public String PED_Declared_Proposal = "PED Declared in Proposal";
	public String Diabetes_Type = "Diabetes Type";
	public String EARNING_STATUS = "Insured earning status";
	public String MONTHLY_INCOME = "Monthly income";
	public String HEIGHT = "Height of the Insured (in cms)";
	public String WEIGHT = "Weight (in kgs)";
	public String PROTABLITY = "Member through Portability";
	public String COPAY_PRECENTAGE = "Co Pay Percentage";
	public String DEPENCY_PROPSER = "Dependency with Proposer";
	public String PASSPORT_NUMBER = "Passport number";
	public String PASSORT_EXPIRY_DATE = "Expiry date of Passport";
	public String PLACE_TRAVEL = "Place of Travel";
	public String VISA_TYPE = "Visa Type";
	public String ASSIGINE_NAME = "Assignee Names";
	public String ASSIGINE_RELATIONSHIP = "Assignee Relationship";
	public String PURPOSE_VISIT = "Purpose of Visit";
	public String CURR_TYP = "Currency Type";
	public String TRIP_DAYS = "Trip Band in Days";
	public String TRIP_BEYOND_180_DAYS = "Trip Beyond 180 days";
	public String PA_COVERGE_OPTED = "PA Coverage Opted";
	public String I_KNOW_MEMBER = "I Know the Member";
	// RiskDetail.riskProperty.simpleProperty value
	public String INR = "INR";

	// RiskDetail.riskProperty.multiSetProperty
	public String DISEASE_DEC = "Disease Declared";

	// RiskDetail.riskProperty.multiSetProperty.multiSetDetail.property
	public String DISEASE_SOURCE = "Pre-Existing Disease Source";
	public String PED_Source = "PED source";
	public String DISEASES = "Diseases";
	public String Details = "Details";

	// riskDetails.partyProperty.simpleProperty
	public String PARTY_TYPE = "Party Type";
	public String ZONE = "Zone";

	// proposerDetails.partyProperty.simpleProperty
	// RiskDetail.PartyProperty.SimpleProperty
	public String PHYSICALLY_CHALLENGED = "Physically Challenged";
	public String ANNUAL_INCOME = "Annual Income";
	public String AADHAAR_NO = "AADHAAR Number(Last 4 Digits)";
	public String TYPE_OF_MEMBER = "Type of Member";
	public String SUB_CAT_OF_MEM = "Sub Category of Member";
	public String PARTY_CLASSFICATION = "Party Classification";
	public String PARTY_SUB_CAT = "Party Sub Category";
	public String POLICY_HOL_TYPE = "Policy Holder Type";
	public String SUB_POLICY_HOL = "Sub Category of Policy Holder";
	// proposerDetails.partyProperty.simpleProperty value
	// RiskDetail.PartyProperty.SimpleProperty value
	public String CUSTOMER = "Customer";
	public String IND = "IND";

	public String Individual = "Individual";
	public String GC = "GC";
	public String GOVT = "GOVT";

	// RiskDetail.riskProperty.simpleProperty
	// policyProperty.simpleProperty
	public String MEMBER_PLAN = "Member Plan";

	// proposerDetails.partyAddress
	// policyRelations
	public String OPERTAION_CODE_ADD = "ADD";
	public String OPERTAION_CODE_UPDATE = "UPDATE";

	// policyProperty.multiSetProperty
	// RiskDetail.riskProperty.simpleProperty
	public String RELATION_WITH_PROPSER = "Relationship with Proposer";
	public String IS_PERSON_PREGNANT = "Is the person proposed for insurance pregnant";
	public String PREGNANT_DATE_DETAILS = "Provide details for insurance presently pregnant? If yes, please mention the expected date of delivery.";
	public String MEMBER_SUM_INSURED = "Member Sum Insured";
	public String HMCLIND4 = "HMCLIND4";
	public String HDIAIND4 = "HDIAIND4";
	public String HDIAFLT4 = "HDIAFLT4";
	public String TDTRIND1 = "TDTRIND1";
	public String HGAIIND2 = "HGAIIND2";
	public String MEDICLASSIC_REVESION= "HMCLIND5";

	public String FAMILY_PACKAGE_OPTED = "Family Package Opted";
	public String LUMP_CANCER = "Lump Sum Cover opted for Cancer";
	public String LUMP_CANCER_SUM_INSURED = "Lump Sum Sum Insured for Cancer";
	public String MEMBER_LEVEL_PLAN = "Member Level Plan";
	public String YNGSTAR1 = "YNGSTAR2";
	public String YNGSTAR3 = "YNGSTAR3";
	public String SENIOR_CITIZEN_TEST_REPORT = "Test Report Compliance Discount Applicable";
	public String SENIOR_TEST_DATE = "Date of Medical Test";
	public String HSCRIND3 = "HSCRIND4";
	public String HSCRIND5 = "HSCRIND5";
	public String GSTN_NUMBER = "GSTN Number";
	public String GSTN_IS_APPLICABLE = "GST Applicable?";
	public String PLAN_A = "PLAN A";
	public String PLAN_B = "PLAN B";
	public String PLANA = "A";
	public String PLANB = "B";
	public String PTCA = "PTCA";
	public String CABG = "CABG";
	public String ASD = "ASD";
	public String VSD = "VSD";
	public String PDA = "PDA";
	public String RFA = "RFA";
	public String CA = "CA";
	public String PROCE_DETAILS = "Procedure Details";
	public String PROCE_UNDERGONE = "Procedure Undergone";
	public String PROCE_DATE = "Procedure Date";
	public String Mode_Travel = "Mode of Travel";
	public String Type_Trip = "Type of Trip";
	public String Duration_Trip = "Duration of Trip in Days";
	public String PLAN_Option = "Premium Rating Option";
	public String NO_OF_DAYS = "No. of Days";
	public String LIMIT_DAILY_CASH = "Hospital Cash Per Day limit";

	public String LIMIT_DAILY_CASH_FLOATER = "Floater Hospital Cash Per Day limit";
	public String NO_OF_DAYS_Floater = "Floater No Of days per policy period";

	public String Diabetics_HOW_LONG = "How long you are suffering from diabetes mellitus?";
	public String FASTING_BLOOD = "Fasting Blood Sugar";
	public String Serum_Creatinine = "Serum Creatinine";
	public String HBA1C = "HBA1C";
	public String EYE_QUESTION = "Any problems relating to eyes?";
	public String kindeyProblems = "Any problems relating to kidneys?";
	public String NON_HELLING_WOUNG = "Any non-healing wound anywhere in the body?";
	public String Insulin = "Are you on Insulin?";
	public String Insulin_YEAR = "Since When (Mention number of years)?";
	public String FASTING_BLOOD_SUGAR = "Fasting Blood Sugar";

	public String DIABETIC_Type = "Diabetes Type";
	public String COMMON = "COMMON";
	public String OCCUPATION = "OCCUPATION";
	public String OCCUINSLVEL = "OCCUINSLVEL";
	public String OCCINSADDON = "ADDONOCCINS";
	public String OCCADDONCOMMON = "ADDONOCCCOMMON";

	public String REDUCTION_WATTING_PERIOD = "Reduction of PED waiting period";
	public String MODIFICATION_OF_ROOM_CATEGORY = "Modification of Room Category";
	public String COVERAGE_NON_MEDICAL = "Coverage for Non-medical Items";
	public String UNLIM_AUTIOMATIC_RESTORATION = "Unlimited Automatic Restoration of Sum Insured";
	public String CUMULATIVE_BOOSTER = "Cumulative Bonus Booster";
	public String HSHPSTD1 = "HSHPSTD1";
	public String ADD = "ADD";
	public String RELATION_CAT = "Relationship Category";
	public String GENREAL_CUSTOMER = "General Customer";
	public String POLICY_CREATED_SUCCESS = "Policy Created Successfully!";
	public String YEARLY_INCOME = "Yearly Income";
	public String PLACE_OF_ORGIN = "Place of Origin";
	public String PLACE_OF_DESTINATION = "Destination";
	public String onloineDiscount = "Online Discount Applicable";
	public String onlinePrecentage = "Online Discount Percentage";
	public String ADDONPRODCUT_COMM_CODE = "AddonProductcommon";
	public String ADDONPRODCUT_INS = "AddonProductcommonIns";
	public String AACCFLT1="AACCFLT1";
	public String portability_PreviouSDetails="Previous Insurance Detail";
	public String portabilityCode="PP1";
	public String portabilityReason="Policy Portability Remarks";
	public String portabilityRemarks="Policy Reasons for Porting";
	public String GENRATE_PROPOSAL="genProposal";
	public String DOCUPLOAD="docUpload";
	public String CKYC="ckyc";
	public String ISSUEQuote="issueQuote";
	public String ISSUEPOLICY="issuepolicy";
    public String COLLECTPREUM="collectPREIUM";
    public String SUPERSTARPRODUCT="HSSSSTD1";
    
    public String BANCA_CODE="Banca Bank Code";
    public String BANCA_BRANCH_CODE="Banca Branch Code";
    
    
    public String PED_Details="PED Details";
    
    public String EMPTY_STR="";
    public String ZONE_CHANGES="Zone Change";
    public String BASE_POLICY="Do you have Base Policy";
}
