/* Generated from ../Carbot_Deskpet.ir by tools/compile_capture.py. */
#pragma once
#include <stddef.h>
#include <stdint.h>
#define CARBOT_CARRIER_HZ 38000U
#define CARBOT_DUTY_CYCLE 0.33f
typedef struct { const char* name; const uint32_t* timings; uint32_t count; } CarbotCapture;
static const uint32_t carbot_Forward[] = {
    3555U, 1094U, 657U, 539U, 1242U, 1127U, 654U, 569U,
    1242U, 552U, 1259U, 524U, 1267U, 1101U, 650U, 1119U,
    703U, 521U, 1240U, 1115U, 706U, 517U, 1264U, 1091U,
    660U, 1123U, 698U, 1110U, 681U, 516U, 1265U, 530U,
    1261U,
};
static const uint32_t carbot_Backward[] = {
    3583U, 518U, 1243U, 1113U, 708U, 514U, 1267U, 516U,
    1245U, 537U, 1244U, 1112U, 679U, 530U, 1292U, 1091U,
    650U, 1132U, 649U, 574U, 1257U, 1098U, 653U, 1130U,
    651U, 1144U, 657U, 539U, 1272U, 1096U, 655U, 569U,
    1273U,
};
static const uint32_t carbot_Stop[] = {
    3563U, 1124U, 657U, 539U, 1293U, 517U, 1264U, 518U,
    1243U, 540U, 1241U, 1114U, 707U, 1102U, 659U, 1111U,
    680U, 529U, 1292U, 1090U, 650U, 1118U, 703U, 1106U,
    655U, 1114U, 707U, 516U, 1265U, 518U, 1243U, 539U,
    1242U,
};
static const uint32_t carbot_Right[] = {
    3531U, 1143U, 658U, 538U, 1243U, 539U, 1242U, 554U,
    1237U, 571U, 1210U, 1133U, 658U, 564U, 1237U, 1118U,
    704U, 519U, 1262U, 1094U, 657U, 1125U, 656U, 1140U,
    651U, 1131U, 650U, 546U, 1245U, 1137U, 654U, 542U,
    1239U,
};
static const uint32_t carbot_Left[] = {
    3563U, 1111U, 700U, 1109U, 652U, 1118U, 653U, 556U,
    1245U, 537U, 1244U, 539U, 1242U, 1140U, 702U, 1093U,
    657U, 539U, 1242U, 540U, 1241U, 542U, 1239U, 1143U,
    658U, 1124U, 657U, 1126U, 655U, 567U, 1244U, 539U,
    1242U,
};
static const uint32_t carbot_LeftB[] = {
    3537U, 1125U, 656U, 1152U, 649U, 1134U, 647U, 550U,
    1241U, 1114U, 677U, 546U, 1235U, 1120U, 681U, 1115U,
    656U, 566U, 1235U, 548U, 1233U, 549U, 1242U, 1113U,
    658U, 566U, 1235U, 1119U, 702U, 521U, 1260U, 523U,
    1238U,
};
static const uint32_t carbot_RightB[] = {
    3557U, 1144U, 657U, 526U, 1265U, 544U, 1237U, 1131U,
    701U, 1082U, 658U, 538U, 1243U, 1139U, 652U, 1116U,
    685U, 538U, 1243U, 1112U, 679U, 1130U, 651U, 546U,
    1235U, 546U, 1245U, 1137U, 654U, 543U, 1238U, 544U,
    1237U,
};
static const uint32_t carbot_LeftF[] = {
    3508U, 1141U, 620U, 602U, 1240U, 529U, 1211U, 1171U,
    630U, 566U, 1215U, 1153U, 628U, 1168U, 623U, 1172U,
    629U, 568U, 1213U, 1143U, 648U, 1172U, 599U, 598U,
    1183U, 1185U, 596U, 601U, 1210U, 610U, 1161U, 622U,
    1159U,
};
static const uint32_t carbot_RightF[] = {
    3590U, 1097U, 654U, 543U, 1238U, 1144U, 677U, 532U,
    1239U, 1117U, 654U, 568U, 1264U, 1092U, 709U, 1087U,
    654U, 543U, 1238U, 1143U, 658U, 525U, 1286U, 1096U,
    655U, 541U, 1291U, 1092U, 659U, 537U, 1244U, 539U,
    1242U, 147883U, 3560U, 1127U, 705U, 518U, 1243U, 1113U,
    658U, 552U, 1239U, 1129U, 703U, 494U, 1287U, 1095U,
    656U, 1126U, 706U, 517U, 1264U, 1092U, 658U, 538U,
    1283U, 1098U, 653U, 544U, 1237U, 1131U, 650U, 573U,
    1269U, 514U, 1237U,
};
static const uint32_t carbot_Fire_1[] = {
    3510U, 1139U, 652U, 544U, 1237U, 1145U, 676U, 1106U,
    655U, 542U, 1239U, 557U, 1244U, 538U, 1283U, 1098U,
    653U, 530U, 1291U, 1104U, 657U, 540U, 1241U, 542U,
    1239U, 1129U, 703U, 1093U, 657U, 1111U, 710U, 513U,
    1238U,
};
static const uint32_t carbot_Fire_2[] = {
    3555U, 1094U, 657U, 1126U, 655U, 1127U, 654U, 569U,
    1242U, 540U, 1241U, 1114U, 707U, 1101U, 650U, 534U,
    1267U, 542U, 1239U, 530U, 1241U, 567U, 1265U, 1092U,
    658U, 1123U, 658U, 565U, 1256U, 526U, 1235U, 1134U,
    657U,
};
static const uint32_t carbot_Boost[] = {
    3536U, 1137U, 654U, 1128U, 704U, 1092U, 658U, 539U,
    1242U, 1126U, 655U, 1141U, 650U, 546U, 1235U, 1147U,
    654U, 542U, 1239U, 543U, 1238U, 545U, 1236U, 1132U,
    710U, 513U, 1238U, 545U, 1236U, 1119U, 702U, 521U,
    1240U,
};
static const CarbotCapture carbot_captures[] = {
    {"Forward", carbot_Forward, sizeof(carbot_Forward) / sizeof(carbot_Forward[0])},
    {"Backward", carbot_Backward, sizeof(carbot_Backward) / sizeof(carbot_Backward[0])},
    {"Stop", carbot_Stop, sizeof(carbot_Stop) / sizeof(carbot_Stop[0])},
    {"Right", carbot_Right, sizeof(carbot_Right) / sizeof(carbot_Right[0])},
    {"Left", carbot_Left, sizeof(carbot_Left) / sizeof(carbot_Left[0])},
    {"LeftB", carbot_LeftB, sizeof(carbot_LeftB) / sizeof(carbot_LeftB[0])},
    {"RightB", carbot_RightB, sizeof(carbot_RightB) / sizeof(carbot_RightB[0])},
    {"LeftF", carbot_LeftF, sizeof(carbot_LeftF) / sizeof(carbot_LeftF[0])},
    {"RightF", carbot_RightF, sizeof(carbot_RightF) / sizeof(carbot_RightF[0])},
    {"Fire_1", carbot_Fire_1, sizeof(carbot_Fire_1) / sizeof(carbot_Fire_1[0])},
    {"Fire_2", carbot_Fire_2, sizeof(carbot_Fire_2) / sizeof(carbot_Fire_2[0])},
    {"Boost", carbot_Boost, sizeof(carbot_Boost) / sizeof(carbot_Boost[0])},
};
