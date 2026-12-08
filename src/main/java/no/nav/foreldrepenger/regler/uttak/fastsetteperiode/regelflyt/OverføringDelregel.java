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
        return rs.hvisRegel(SjekkOmOverføringPgaInnleggelse.ID, "Er det søkt om overføring som følge av innleggelse på institusjon?")
            .hvis(new SjekkOmOverføringPgaInnleggelse(),
                sjekkOmGradertOverføring(Oppfylt.opprett("UT1173", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_INNLAGT, true), "UT1363", "UT1364",
                    InnvilgetÅrsak.OVERFØRING_ANNEN_PART_INNLAGT))
            .ellers(sjekkOmOverføringPgaSykdomSkade());
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmOverføringPgaSykdomSkade() {
        return rs.hvisRegel(SjekkOmOverføringPgaSykdomSkade.ID, "Er det søkt om overføring som følge av sykdom/skade?")
            .hvis(new SjekkOmOverføringPgaSykdomSkade(),
                sjekkOmGradertOverføring(Oppfylt.opprett("UT1172", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_SYKDOM_SKADE, true), "UT1365", "UT1366",
                    InnvilgetÅrsak.OVERFØRING_ANNEN_PART_SYKDOM_SKADE))
            .ellers(sjekkOmOverføringPgaAleneomsorgEllerIkkeRett());
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmGradertOverføring(Specification<FastsettePeriodeGrunnlag> ikkeGradert,
                                                                             String idGradertInnvilget,
                                                                             String idGraderingAvslått,
                                                                             InnvilgetÅrsak overføringÅrsak) {
        var gradertInnvilget = Oppfylt.opprett(idGradertInnvilget, InnvilgetÅrsak.GRADERING_KVOTE_ELLER_OVERFØRT_KVOTE, true);
        var graderingAvslått = Oppfylt.opprettMedAvslåttGradering(idGraderingAvslått, overføringÅrsak,
            GraderingIkkeInnvilgetÅrsak.AVSLAG_PGA_FOR_TIDLIG_GRADERING, true);

        var innenforUkerReservertMor = rs.hvisRegel(SjekkOmPeriodenInnenforUkerReservertMor.ID,
                "Er perioden innenfor ukene etter fødsel som er forbeholdt mor?")
            .hvis(new SjekkOmPeriodenInnenforUkerReservertMor(), graderingAvslått)
            .ellers(gradertInnvilget);

        var gjelderFødsel = rs.hvisRegel(SjekkOmSøknadGjelderTerminEllerFødsel.ID, SjekkOmSøknadGjelderTerminEllerFødsel.BESKRIVELSE)
            .hvis(new SjekkOmSøknadGjelderTerminEllerFødsel(), innenforUkerReservertMor)
            .ellers(gradertInnvilget);

        var erSøkerMor = rs.hvisRegel(SjekkOmSøkerErMor.ID, SjekkOmSøkerErMor.BESKRIVELSE)
            .hvis(new SjekkOmSøkerErMor(), gjelderFødsel)
            .ellers(gradertInnvilget);

        return rs.hvisRegel(SjekkOmGradertPeriode.ID, SjekkOmGradertPeriode.BESKRIVELSE)
            .hvis(new SjekkOmGradertPeriode(), erSøkerMor)
            .ellers(ikkeGradert);
    }

    private Specification<FastsettePeriodeGrunnlag> sjekkOmOverføringPgaAleneomsorgEllerIkkeRett() {
        return rs.hvisRegel(SjekkOmOverføringPgaAleneomsorg.ID,
                "Er det søkt om overføring som følge av aleneomsorg eller annen forelder ikke har rett?")
            .hvis(new SjekkOmOverføringPgaAleneomsorg(),
                sjekkOmGradertOverføring(Oppfylt.opprett("UT1174", InnvilgetÅrsak.OVERFØRING_ALENEOMSORG, true), "UT1367", "UT1368",
                    InnvilgetÅrsak.OVERFØRING_ALENEOMSORG))
            .ellers(sjekkOmGradertOverføring(Oppfylt.opprett("UT1175", InnvilgetÅrsak.OVERFØRING_ANNEN_PART_IKKE_RETT, true), "UT1369", "UT1370",
                InnvilgetÅrsak.OVERFØRING_ANNEN_PART_IKKE_RETT));
    }
}
