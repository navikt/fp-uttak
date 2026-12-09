package no.nav.foreldrepenger.regler.uttak.fastsetteperiode;

import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.RegelGrunnlagTestBuilder.ARBEIDSFORHOLD_1;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.DokumentasjonVurdering.ER_ALENEOMSORG_GODKJENT;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.DokumentasjonVurdering.ER_BARE_SØKER_RETT_GODKJENT;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.DokumentasjonVurdering.INNLEGGELSE_ANNEN_FORELDER_GODKJENT;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.DokumentasjonVurdering.SYKDOM_ANNEN_FORELDER_GODKJENT;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OverføringÅrsak.ALENEOMSORG;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OverføringÅrsak.ANNEN_FORELDER_IKKE_RETT;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OverføringÅrsak.INNLEGGELSE;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OverføringÅrsak.SYKDOM_ELLER_SKADE;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Perioderesultattype.INNVILGET;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Perioderesultattype.MANUELL_BEHANDLING;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Stønadskontotype.FEDREKVOTE;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Stønadskontotype.FELLESPERIODE;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Stønadskontotype.FORELDREPENGER_FØR_FØDSEL;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Stønadskontotype.MØDREKVOTE;
import static no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Søknadstype.FØDSEL;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.AktivitetIdentifikator;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.AnnenPart;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.AnnenpartUttakPeriode;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.AnnenpartUttakPeriodeAktivitet;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.DokumentasjonVurdering;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Kontoer;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OppgittPeriode;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.OverføringÅrsak;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Periode;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Stønadskontotype;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag.Utbetalingsgrad;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.GraderingIkkeInnvilgetÅrsak;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.IkkeOppfyltÅrsak;
import no.nav.foreldrepenger.regler.uttak.fastsetteperiode.utfall.InnvilgetÅrsak;

class OverføringOrkestreringTest extends FastsettePerioderRegelOrkestreringTestBase {

    @Test
    void innvilgelse_fedrekvote_overføring_når_bruker_en_tom_for_sine_konto_skal_gå_automatisk() {
        //Mødrekvote og fellesperiode brukes opp før øverføring av fedrekvote
        var fødselsdato = LocalDate.of(2020, 1, 21);
        var mødrekvote = oppgittPeriode(MØDREKVOTE, fødselsdato, fødselsdato.plusWeeks(6).minusDays(1));
        var fellesperiode = oppgittPeriode(FELLESPERIODE, fødselsdato.plusWeeks(6), fødselsdato.plusWeeks(8).minusDays(1));
        var overføring = OppgittPeriode.forOverføring(FEDREKVOTE, fødselsdato.plusWeeks(8), fødselsdato.plusWeeks(11), INNLEGGELSE, fødselsdato,
            fødselsdato, INNLEGGELSE_ANNEN_FORELDER_GODKJENT);
        var kontoer = new Kontoer.Builder().konto(konto(FEDREKVOTE, 10))
            .konto(konto(MØDREKVOTE, 30))
            .konto(konto(FELLESPERIODE, 15))
            .konto(konto(FORELDREPENGER_FØR_FØDSEL, 15));
        var grunnlag = basicGrunnlagMor(fødselsdato).kontoer(kontoer).søknad(søknad(FØDSEL, mødrekvote, fellesperiode, overføring));
        var resultat = fastsettPerioder(grunnlag);

        //         1. mk
        //         2. fellesperiode
        //         3. overføring innvilget
        //         4. overføring til manuell pga tom dager
        assertThat(resultat).hasSize(4);
        assertThat(resultat.get(2).uttakPeriode().getOverføringÅrsak()).isEqualTo(INNLEGGELSE);
        assertThat(resultat.get(2).uttakPeriode().getPerioderesultattype()).isEqualTo(INNVILGET);
        assertThat(resultat.get(2).uttakPeriode().getPeriodeResultatÅrsak()).isEqualTo(InnvilgetÅrsak.OVERFØRING_ANNEN_PART_INNLAGT);

        assertThat(resultat.get(3).uttakPeriode().getOverføringÅrsak()).isEqualTo(INNLEGGELSE);
        assertThat(resultat.get(3).uttakPeriode().getPerioderesultattype()).isEqualTo(MANUELL_BEHANDLING);
        assertThat(resultat.get(3).uttakPeriode().getPeriodeResultatÅrsak()).isEqualTo(IkkeOppfyltÅrsak.IKKE_STØNADSDAGER_IGJEN);
    }

    @Test
    void innvilgelse_mødrekvote_overføring_når_bruker_en_tom_for_sine_konto_skal_gå_automatisk() {
        //Fedrekvote og fellesperiode brukes opp før øverføring av mødrekvote
        var fødselsdato = LocalDate.of(2020, 1, 21);
        var fedrekvote = oppgittPeriode(FEDREKVOTE, fødselsdato.plusWeeks(9), fødselsdato.plusWeeks(11).minusDays(1));
        var overføring = OppgittPeriode.forOverføring(MØDREKVOTE, fødselsdato.plusWeeks(11), fødselsdato.plusWeeks(14), SYKDOM_ELLER_SKADE,
            fødselsdato, fødselsdato, SYKDOM_ANNEN_FORELDER_GODKJENT);
        var kontoer = new Kontoer.Builder().konto(konto(FEDREKVOTE, 10))
            .konto(konto(MØDREKVOTE, 40))
            .konto(konto(FELLESPERIODE, 15))
            .konto(konto(FORELDREPENGER_FØR_FØDSEL, 15));
        var annenPart = new AnnenPart.Builder().uttaksperiode(innvilget(fødselsdato, fødselsdato.plusWeeks(6).minusDays(1), MØDREKVOTE))
            .uttaksperiode(innvilget(fødselsdato.plusWeeks(6), fødselsdato.plusWeeks(9).minusDays(1), FELLESPERIODE));
        var grunnlag = basicGrunnlagFar(fødselsdato).kontoer(kontoer).søknad(søknad(FØDSEL, fedrekvote, overføring)).annenPart(annenPart);
        var resultat = fastsettPerioder(grunnlag);

        //         1. fk
        //         2. overføring innvilget
        //         3. overføring til manuell pga tom dager
        assertThat(resultat).hasSize(3);
        assertThat(resultat.get(1).uttakPeriode().getOverføringÅrsak()).isEqualTo(SYKDOM_ELLER_SKADE);
        assertThat(resultat.get(1).uttakPeriode().getPerioderesultattype()).isEqualTo(INNVILGET);
        assertThat(resultat.get(1).uttakPeriode().getPeriodeResultatÅrsak()).isEqualTo(InnvilgetÅrsak.OVERFØRING_ANNEN_PART_SYKDOM_SKADE);

        assertThat(resultat.get(2).uttakPeriode().getOverføringÅrsak()).isEqualTo(SYKDOM_ELLER_SKADE);
        assertThat(resultat.get(2).uttakPeriode().getPerioderesultattype()).isEqualTo(MANUELL_BEHANDLING);
        assertThat(resultat.get(2).uttakPeriode().getPeriodeResultatÅrsak()).isEqualTo(IkkeOppfyltÅrsak.IKKE_STØNADSDAGER_IGJEN);
    }

    @ParameterizedTest
    @MethodSource("overføringÅrsaker")
    void far_gradert_overføring_av_mødrekvote_innvilges_med_gradering(OverføringÅrsak årsak, DokumentasjonVurdering vurdering) {
        var fødselsdato = LocalDate.of(2020, 1, 21);
        var fom = fødselsdato.plusWeeks(8);
        var overføring = gradertOverføring(MØDREKVOTE, fom, fom.plusWeeks(2).minusDays(1), årsak, vurdering);
        var grunnlag = basicGrunnlagFar(fødselsdato).søknad(søknad(FØDSEL, overføring));

        var resultat = fastsettPerioder(grunnlag);

        assertThat(resultat).hasSize(1);
        var periode = resultat.getFirst().uttakPeriode();
        assertThat(periode.getPerioderesultattype()).isEqualTo(INNVILGET);
        assertThat(periode.getPeriodeResultatÅrsak()).isEqualTo(InnvilgetÅrsak.GRADERING_KVOTE_ELLER_OVERFØRT_KVOTE);
        assertThat(periode.getOverføringÅrsak()).isEqualTo(årsak);
        assertThat(periode.erGraderingInnvilget()).isTrue();
        assertThat(periode.getUtbetalingsgrad(ARBEIDSFORHOLD_1)).isEqualTo(new Utbetalingsgrad(60));
        assertThat(periode.getTrekkdager(ARBEIDSFORHOLD_1)).isEqualTo(new Trekkdager(6));
    }

    @ParameterizedTest
    @MethodSource("overføringÅrsaker")
    void mor_gradert_overføring_av_fedrekvote_innenfor_6_uker_etter_fødsel_innvilges_med_avslått_gradering(OverføringÅrsak årsak,
                                                                                                         DokumentasjonVurdering vurdering) {
        var fødselsdato = LocalDate.of(2020, 1, 21);
        var mødrekvoteFør = oppgittPeriode(MØDREKVOTE, fødselsdato, fødselsdato.plusWeeks(3).minusDays(1));
        var overføring = gradertOverføring(FEDREKVOTE, fødselsdato.plusWeeks(3), fødselsdato.plusWeeks(4).minusDays(1), årsak, vurdering);
        var mødrekvoteEtter = oppgittPeriode(MØDREKVOTE, fødselsdato.plusWeeks(4), fødselsdato.plusWeeks(6).minusDays(1));
        var grunnlag = basicGrunnlagMor(fødselsdato).søknad(søknad(FØDSEL, mødrekvoteFør, overføring, mødrekvoteEtter));

        var resultat = fastsettPerioder(grunnlag);

        assertThat(resultat).hasSize(3);
        var periode = resultat.get(1).uttakPeriode();
        assertThat(periode.getStønadskontotype()).isEqualTo(FEDREKVOTE);
        assertThat(periode.getPerioderesultattype()).isEqualTo(INNVILGET);
        assertThat(periode.getPeriodeResultatÅrsak()).isEqualTo(forventetInnvilgetÅrsak(årsak));
        assertThat(periode.getOverføringÅrsak()).isEqualTo(årsak);
        assertThat(periode.erGraderingInnvilget()).isFalse();
        assertThat(periode.getGraderingIkkeInnvilgetÅrsak()).isEqualTo(GraderingIkkeInnvilgetÅrsak.AVSLAG_PGA_FOR_TIDLIG_GRADERING);
        assertThat(periode.getTrekkdager(ARBEIDSFORHOLD_1)).isEqualTo(new Trekkdager(5));
    }

    @Test
    void mor_gradert_overføring_av_fedrekvote_etter_6_uker_innvilges_med_gradering() {
        var fødselsdato = LocalDate.of(2020, 1, 21);
        var mødrekvote = oppgittPeriode(MØDREKVOTE, fødselsdato, fødselsdato.plusWeeks(6).minusDays(1));
        var overføring = gradertOverføring(FEDREKVOTE, fødselsdato.plusWeeks(6), fødselsdato.plusWeeks(8).minusDays(1), SYKDOM_ELLER_SKADE,
            SYKDOM_ANNEN_FORELDER_GODKJENT);
        var grunnlag = basicGrunnlagMor(fødselsdato).søknad(søknad(FØDSEL, mødrekvote, overføring));

        var resultat = fastsettPerioder(grunnlag);

        assertThat(resultat).hasSize(2);
        var periode = resultat.get(1).uttakPeriode();
        assertThat(periode.getPerioderesultattype()).isEqualTo(INNVILGET);
        assertThat(periode.getPeriodeResultatÅrsak()).isEqualTo(InnvilgetÅrsak.GRADERING_KVOTE_ELLER_OVERFØRT_KVOTE);
        assertThat(periode.getOverføringÅrsak()).isEqualTo(SYKDOM_ELLER_SKADE);
        assertThat(periode.erGraderingInnvilget()).isTrue();
        assertThat(periode.getUtbetalingsgrad(ARBEIDSFORHOLD_1)).isEqualTo(new Utbetalingsgrad(60));
        assertThat(periode.getTrekkdager(ARBEIDSFORHOLD_1)).isEqualTo(new Trekkdager(6));
    }

    private static Stream<Arguments> overføringÅrsaker() {
        return Stream.of(Arguments.of(INNLEGGELSE, INNLEGGELSE_ANNEN_FORELDER_GODKJENT),
            Arguments.of(SYKDOM_ELLER_SKADE, SYKDOM_ANNEN_FORELDER_GODKJENT),
            Arguments.of(ALENEOMSORG, ER_ALENEOMSORG_GODKJENT),
            Arguments.of(ANNEN_FORELDER_IKKE_RETT, ER_BARE_SØKER_RETT_GODKJENT));
    }

    private static InnvilgetÅrsak forventetInnvilgetÅrsak(OverføringÅrsak årsak) {
        return switch (årsak) {
            case INNLEGGELSE -> InnvilgetÅrsak.OVERFØRING_ANNEN_PART_INNLAGT;
            case SYKDOM_ELLER_SKADE -> InnvilgetÅrsak.OVERFØRING_ANNEN_PART_SYKDOM_SKADE;
            case ALENEOMSORG -> InnvilgetÅrsak.OVERFØRING_ALENEOMSORG;
            case ANNEN_FORELDER_IKKE_RETT -> InnvilgetÅrsak.OVERFØRING_ANNEN_PART_IKKE_RETT;
        };
    }

    private static OppgittPeriode gradertOverføring(Stønadskontotype stønadskontotype,
                                                    LocalDate fom,
                                                    LocalDate tom,
                                                    OverføringÅrsak årsak,
                                                    DokumentasjonVurdering vurdering) {
        return OppgittPeriode.forGradertOverføring(stønadskontotype, fom, tom, årsak, BigDecimal.valueOf(40), Set.of(ARBEIDSFORHOLD_1), fom, fom,
            vurdering);
    }

    private AnnenpartUttakPeriode innvilget(LocalDate fom, LocalDate tom, Stønadskontotype stønadskontotype) {
        var aktivitet = new AnnenpartUttakPeriodeAktivitet(AktivitetIdentifikator.forFrilans(), stønadskontotype,
            new Trekkdager(Virkedager.beregnAntallVirkedager(new Periode(fom, tom))), Utbetalingsgrad.FULL);
        return AnnenpartUttakPeriode.Builder.uttak(fom, tom).uttakPeriodeAktivitet(aktivitet).build();
    }
}
