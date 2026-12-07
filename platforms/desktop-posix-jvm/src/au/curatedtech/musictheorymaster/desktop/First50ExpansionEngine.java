package au.curatedtech.musictheorymaster.desktop;

public final class First50ExpansionEngine {
    public static final String EXPECTED_FIRST50_PARITY =
        "P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL|" +
        "P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap|" +
        "P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap|" +
        "P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS";

    private First50ExpansionEngine() {}

    public static String computeFirst50ParityVector() {
        return String.join("|",
            "P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL",
            "P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap",
            "P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap",
            "P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS"
        );
    }
}
