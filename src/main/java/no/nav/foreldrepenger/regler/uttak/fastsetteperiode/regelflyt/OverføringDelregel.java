package no.nav.foreldrepenger.regler.uttak.fastsetteperiode.regelflyt;

import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.FastsettePeriodeGrunnlag;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmGradertPeriode;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmOverføringPgaAleneomsorg;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmOverføringPgaInnleggelse;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmOverføringPgaSykdomSkade;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmPeriodenInnenforUkerReservertMor;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmSøkerErMor;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.betingelser.SjekkOmSøknadGjelderTerminEllerFødsel;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.GraderingIkkeInnvilgetÅrsak;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.InnvilgetÅrsak;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.Oppfylt;
import no.nav.fpsak.nare.RuleService;
import no.nav.fpsak.nare.Ruleset;
import no.nav.fpsak.nare.doc.RuleDocumentation;
import no.nav.fpsak.nare.specification.Specification;

/**
 * Delregel innenfor regeltjenesten FastsettePeriodeRegel som fastsetter uttakperioder som inneholder delregelen for
 * innvilgelse av overføring av mødrekvote og fedrekvote.
 * <p>
 * Utfall definisjoner:<br>
 * <p>
 * Utfall INNVILGET:<br>
 * - Perioden er avklart at har gyldig grunn for overføring.<br>
 * - Perioden kan graderes uansett overføringsårsak (§ 14-16).
 *   Mor kan ikke gradere i ukene etter fødsel som er forbeholdt henne (§ 14-16 andre ledd).<br>
 * <p>
 */

@RuleDocumentation(OverføringDelregel.ID)
public class OverføringDelregel implements RuleService<FastsettePeriodeGrunnlag> {

    static final String ID = "FP_VK 9";

    private final Ruleset<FastsettePeriodeGrunnlag> rs = new Ruleset<>();

    public OverføringDelregel() {
        // For regeldokumentasjon
    }

    @Override
    public Specification<FastsettePeriodeGrunnlag> getSpecification() {
        return rs.hvisRegel(SjekkOmGradertPeriode.ID, SjekkOmGradertPeriode.BESKRIVELSE)
            .hvis(new SjekkOmGradertPeriode(), sjekkOmSøkerErMor())
            .ellers(sjekkOmOverføringPgaInnleggelse(OverføringDelregel::ikkeGradertOverføring));
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmSøkerErMor() {
        var gradertInnvilget = Oppfylt.opprett("UT1363", InnvilgetÅrsak.GRADERING_KVOTE_ELLER_OVERFØRT_KVOTE, true);

        var innenforUkerReservertMor = rs.hvisRegel(SjekkOmPeriodenInnenforUkerReservertMor.ID,
                "Er perioden innenfor ukene etter fødsel som er forbeholdt mor?")
            .hvis(new SjekkOmPeriodenInnenforUkerReservertMor(), sjekkOmOverføringPgaInnleggelse(OverføringDelregel::graderingAvslått))
            .ellers(gradertInnvilget);

        var gjelderFødsel = rs.hvisRegel(SjekkOmSøknadGjelderTerminEllerFødsel.ID, SjekkOmSøknadGjelderTerminEllerFødsel.BESKRIVELSE)
            .hvis(new SjekkOmSøknadGjelderTerminEllerFødsel(), innenforUkerReservertMor)
            .ellers(gradertInnvilget);

        return rs.hvisRegel(SjekkOmSøkerErMor.ID, SjekkOmSøkerErMor.BESKRIVELSE)
            .hvis(new SjekkOmSøkerErMor(), gjelderFødsel)
            .ellers(gradertInnvilget);
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmOverføringPgaInnleggelse(Utfall utfall) {
        return rs.hvisRegel(SjekkOmOverføringPgaInnleggelse.ID, "Er det søkt om overføring som følge av innleggelse på institusjon?")
            .hvis(new SjekkOmOverføringPgaInnleggelse(), utfall.lag(Overføring.INNLEGGELSE))
            .ellers(sjekkOmOverføringPgaSykdomSkade(utfall));
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmOverføringPgaSykdomSkade(Utfall utfall) {
        return rs.hvisRegel(SjekkOmOverføringPgaSykdomSkade.ID, "Er det søkt om overføring som følge av sykdom/skade?")
            .hvis(new SjekkOmOverføringPgaSykdomSkade(), utfall.lag(Overføring.SYKDOM_SKADE))
            .ellers(sjekkOmOverføringPgaAleneomsorgEllerIkkeRett(utfall));
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmOverføringPgaAleneomsorgEllerIkkeRett(Utfall utfall) {
        return rs.hvisRegel(SjekkOmOverføringPgaAleneomsorg.ID,
                "Er det søkt om overføring som følge av aleneomsorg eller annen forelder ikke har rett?")
            .hvis(new SjekkOmOverføringPgaAleneomsorg(), utfall.lag(Overføring.ALENEOMSORG))
            .ellers(utfall.lag(Overføring.IKKE_RETT));
    }

    private static Specification<FastsettePeriodeGrunnlag> ikkeGradertOverføring(Overføring overføring) {
        return Oppfylt.opprett(overføring.idIkkeGradert, overføring.innvilgetÅrsak, true);
    }

    private static Specification<FastsettePeriodeGrunnlag> graderingAvslått(Overføring overføring) {
        return Oppfylt.opprettMedAvslåttGradering(overføring.idGraderingAvslått, overføring.innvilgetÅrsak,
            GraderingIkkeInnvilgetÅrsak.AVSLAG_PGA_FOR_TIDLIG_GRADERING, true);
    }

    @FunctionalInterface
    private interface Utfall {
        Specification<FastsettePeriodeGrunnlag> lag(Overføring overføring);
    }

    private enum Overføring {
        INNLEGGELSE("UT1173", "UT1364", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_INNLAGT),
        SYKDOM_SKADE("UT1172", "UT1365", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_SYKDOM_SKADE),
        ALENEOMSORG("UT1174", "UT1366", InnvilgetÅrsak.OVERFØRING_ALENEOMSORG),
        IKKE_RETT("UT1175", "UT1367", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_IKKE_RETT);

        private final String idIkkeGradert;
        private final String idGraderingAvslått;
        private final InnvilgetÅrsak innvilgetÅrsak;

        Overføring(String idIkkeGradert, String idGraderingAvslått, InnvilgetÅrsak innvilgetÅrsak) {
            this.idIkkeGradert = idIkkeGradert;
            this.idGraderingAvslått = idGraderingAvslått;
            this.innvilgetÅrsak = innvilgetÅrsak;
        }
    }
}
