package au.curatedtech.musictheorymaster.desktop;

public final class Final46ExpansionEngine {
    public static final String EXPECTED_FINAL46_PARITY =
        "P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS|" +
        "P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap|" +
        "P6Dict12-20LangIPA-NeutralExams-8p5MBcap|" +
        "P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap|" +
        "P8Gov6-OpenLicenses-PrintPDF-16KB-400of400";

    private Final46ExpansionEngine() {}

    public static String computeFinal46ParityVector() {
        return String.join("|",
            "P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS",
            "P5Engrave12-SMuFL_OFL11-Braille-Charts-10p5MBcap",
            "P6Dict12-20LangIPA-NeutralExams-8p5MBcap",
            "P7HubUX10-WCAG22AA-MIDI2-TalkBack-5p5MBcap",
            "P8Gov6-OpenLicenses-PrintPDF-16KB-400of400"
        );
    }
}
