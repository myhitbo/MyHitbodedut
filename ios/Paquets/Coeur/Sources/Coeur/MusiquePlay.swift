// Les morceaux que la version Play livre (MusiquePlay.kt) : la seule liste qu'iOS livre, la liste « hors
// Play » étant vide pour elle (src/musique_play/MusiqueHorsPlay.kt, PUBLICATION_PLAY_STORE.md § 3.2). La table
// est recopiée par programme du Kotlin, dans le même ordre : les nouveaux vont en fin de liste, le
// morceau par défaut ne change pas. Les ressources d'Android y sont nommées : `rawRes` est le nom du
// fichier livré (`Musique/<rawRes>.m4a` dans musique.json), `titleRes` la clé de son titre.

/// Les morceaux livrés avec l'application.
public enum MusiquePlay {

    /// Un morceau livré (Bundled de MusiquePlay.kt) : son identifiant, son fichier et la clé de son titre.
    public struct Bundled: Sendable, Hashable {
        public let id: String
        /// Le nom de la ressource audio (R.raw.x d'Android), qui est aussi celui du fichier d'iOS.
        public let rawRes: String
        /// La clé du titre dans le catalogue (R.string.x d'Android).
        public let titleRes: String

        public init(id: String, rawRes: String, titleRes: String) {
            self.id = id
            self.rawRes = rawRes
            self.titleRes = titleRes
        }
    }

    /// Les morceaux de la liste Play qu'iOS ne livre pas (décision du propriétaire, 01/12 et 02/12) : sur iPhone,
    /// Shneor Lerer, Noam Shpayer et Ianir (remis le 02/12) ; המלך בשדה et le Yanuka restent sur Android et le site.
    /// L'export les saute (tools/export_contenu/export.py, HORS_IOS) ; `morceaux` est la liste d'Android sans eux, dans
    /// son ordre. Avant, du 26/11 au 01/12, c'était l'inverse : les morceaux de Lerer et du Yanuka entrés par les PR 53
    /// et 54 restaient hors de l'app, pour son poids (PORTAGE.md § 6.1).
    public static let horsIOS: [String] = [
        "hamelech_basade", "yanuka_nigoun_3", "yanuka_a_part_of_me", "yanuka_anticipation", "yanuka_harping_his_praise", "yanuka_listening_to_the_heart",
        "yanuka_shlomo_yehuda", "yanuka_shlomo_yehuda_2", "yanuka_the_king_will_return", "yanuka_the_truth_will_rise",
        "yanuka_yearning",
    ]

    /// MORCEAUX, dans l'ordre du Kotlin, sans `horsIOS` : le premier est le morceau par défaut.
    public static let morceaux: [Bundled] = [
        Bundled(id: "shpayer_beyond", rawRes: "shpayer_beyond", titleRes: "track_shpayer_beyond"),
        Bundled(id: "shpayer_afilou", rawRes: "shpayer_afilou", titleRes: "track_shpayer_afilou"),
        Bundled(id: "shpayer_kenout", rawRes: "shpayer_kenout", titleRes: "track_shpayer_kenout"),
        Bundled(id: "shpayer_esh_kamanche", rawRes: "shpayer_esh_kamanche", titleRes: "track_shpayer_esh_kamanche"),
        Bundled(id: "shpayer_hithadshout", rawRes: "shpayer_hithadshout", titleRes: "track_shpayer_hithadshout"),
        Bundled(id: "shpayer_pnima", rawRes: "shpayer_pnima", titleRes: "track_shpayer_pnima"),
        Bundled(id: "shpayer_tunnels_end", rawRes: "shpayer_tunnels_end", titleRes: "track_shpayer_tunnels_end"),
        Bundled(id: "shpayer_ki_hine_kahomer", rawRes: "shpayer_ki_hine_kahomer", titleRes: "track_shpayer_ki_hine_kahomer"),
        Bundled(id: "ianir_mirage", rawRes: "ianir_mirage", titleRes: "track_ianir_mirage"),
        Bundled(id: "ianir_al_harega", rawRes: "ianir_al_harega", titleRes: "track_ianir_al_harega"),
        Bundled(id: "ianir_hello", rawRes: "ianir_hello", titleRes: "track_ianir_hello"),
        Bundled(id: "ianir_baal_shem_tov", rawRes: "ianir_baal_shem_tov", titleRes: "track_ianir_baal_shem_tov"),
        Bundled(id: "ianir_berditchev", rawRes: "ianir_berditchev", titleRes: "track_ianir_berditchev"),
        Bundled(id: "ianir_kol_bayaar", rawRes: "ianir_kol_bayaar", titleRes: "track_ianir_kol_bayaar"),
        Bundled(id: "ianir_yohanan_hasandlar", rawRes: "ianir_yohanan_hasandlar", titleRes: "track_ianir_yohanan_hasandlar"),
        Bundled(id: "ianir_haleluhu", rawRes: "ianir_haleluhu", titleRes: "track_ianir_haleluhu"),
        Bundled(id: "ianir_houppa", rawRes: "ianir_houppa", titleRes: "track_ianir_houppa"),
        Bundled(id: "ianir_eden_el_salvador", rawRes: "ianir_eden_el_salvador", titleRes: "track_ianir_eden_el_salvador"),
        Bundled(id: "ianir_hakol_milfanekha", rawRes: "ianir_hakol_milfanekha", titleRes: "track_ianir_hakol_milfanekha"),
        Bundled(id: "ianir_kabbalat_chabbat", rawRes: "ianir_kabbalat_chabbat", titleRes: "track_ianir_kabbalat_chabbat"),
        Bundled(id: "ianir_bessarabie", rawRes: "ianir_bessarabie", titleRes: "track_ianir_bessarabie"),
        Bundled(id: "nigunim_for_neshama_shneor_lerer", rawRes: "nigunim_for_neshama_shneor_lerer", titleRes: "track_nigunim_for_neshama_shneor_lerer"),
        Bundled(id: "chabad_shabbos_shneor_lerer", rawRes: "chabad_shabbos_shneor_lerer", titleRes: "track_chabad_shabbos_shneor_lerer"),
        Bundled(id: "chabad_yamim_noraim_shneor_lerer", rawRes: "chabad_yamim_noraim_shneor_lerer", titleRes: "track_chabad_yamim_noraim_shneor_lerer"),
        Bundled(id: "relaxing_chabad_melodies_shneor_lerer", rawRes: "relaxing_chabad_melodies_shneor_lerer", titleRes: "track_relaxing_chabad_melodies_shneor_lerer"),
        Bundled(id: "tzomo_lecho_s_lerer", rawRes: "tzomo_lecho_s_lerer", titleRes: "track_tzomo_lecho_s_lerer"),
        Bundled(id: "vehi_sheamda_s_lerer", rawRes: "vehi_sheamda_s_lerer", titleRes: "track_vehi_sheamda_s_lerer"),
        Bundled(id: "vehi_sheamda_piano_shneor_lerer", rawRes: "vehi_sheamda_piano_shneor_lerer", titleRes: "track_vehi_sheamda_piano_shneor_lerer"),
        Bundled(id: "lerer_anim_zemirot", rawRes: "lerer_anim_zemirot", titleRes: "track_lerer_anim_zemirot"),
        Bundled(id: "lerer_ani_maamin", rawRes: "lerer_ani_maamin", titleRes: "track_lerer_ani_maamin"),
        Bundled(id: "lerer_nigun_abaal_shem_tov_for_babies", rawRes: "lerer_nigun_abaal_shem_tov_for_babies", titleRes: "track_lerer_nigun_abaal_shem_tov_for_babies"),
        Bundled(id: "lerer_acheinu", rawRes: "lerer_acheinu", titleRes: "track_lerer_acheinu"),
        Bundled(id: "lerer_berditchever_nigun", rawRes: "lerer_berditchever_nigun", titleRes: "track_lerer_berditchever_nigun"),
        Bundled(id: "lerer_keli_ata", rawRes: "lerer_keli_ata", titleRes: "track_lerer_keli_ata"),
        Bundled(id: "lerer_ki_hinei_kachomer", rawRes: "lerer_ki_hinei_kachomer", titleRes: "track_lerer_ki_hinei_kachomer"),
        Bundled(id: "lerer_oy_rebbe_piano", rawRes: "lerer_oy_rebbe_piano", titleRes: "track_lerer_oy_rebbe_piano"),
        Bundled(id: "lerer_oyfn_pripetchik", rawRes: "lerer_oyfn_pripetchik", titleRes: "track_lerer_oyfn_pripetchik"),
        Bundled(id: "lerer_shamil_nigun", rawRes: "lerer_shamil_nigun", titleRes: "track_lerer_shamil_nigun"),
        Bundled(id: "lerer_yaale_tachanuneinu", rawRes: "lerer_yaale_tachanuneinu", titleRes: "track_lerer_yaale_tachanuneinu"),
        Bundled(id: "lerer_hanuka_songs", rawRes: "lerer_hanuka_songs", titleRes: "track_lerer_hanuka_songs"),
        Bundled(id: "lerer_purim_songs", rawRes: "lerer_purim_songs", titleRes: "track_lerer_purim_songs"),
        Bundled(id: "lerer_passover_melodies", rawRes: "lerer_passover_melodies", titleRes: "track_lerer_passover_melodies"),
        Bundled(id: "lerer_nigun_shabbat_yom_tov", rawRes: "lerer_nigun_shabbat_yom_tov", titleRes: "track_lerer_nigun_shabbat_yom_tov"),
        Bundled(id: "lerer_chabad_jazz", rawRes: "lerer_chabad_jazz", titleRes: "track_lerer_chabad_jazz"),
        Bundled(id: "lerer_relaxing_flowing_water_1", rawRes: "lerer_relaxing_flowing_water_1", titleRes: "track_lerer_relaxing_flowing_water_1"),
        Bundled(id: "lerer_relaxing_flowing_water_2", rawRes: "lerer_relaxing_flowing_water_2", titleRes: "track_lerer_relaxing_flowing_water_2"),
        Bundled(id: "lerer_nigunim_rav_hillel_1", rawRes: "lerer_nigunim_rav_hillel_1", titleRes: "track_lerer_nigunim_rav_hillel_1"),
        Bundled(id: "lerer_nigunim_rav_hillel_2", rawRes: "lerer_nigunim_rav_hillel_2", titleRes: "track_lerer_nigunim_rav_hillel_2"),
        Bundled(id: "lerer_nigunim_rav_hillel_3", rawRes: "lerer_nigunim_rav_hillel_3", titleRes: "track_lerer_nigunim_rav_hillel_3"),
        Bundled(id: "lerer_nigunim_rav_hillel_4", rawRes: "lerer_nigunim_rav_hillel_4", titleRes: "track_lerer_nigunim_rav_hillel_4"),
        Bundled(id: "lerer_nigunim_for_babies_4_1", rawRes: "lerer_nigunim_for_babies_4_1", titleRes: "track_lerer_nigunim_for_babies_4_1"),
        Bundled(id: "lerer_nigunim_for_babies_4_2", rawRes: "lerer_nigunim_for_babies_4_2", titleRes: "track_lerer_nigunim_for_babies_4_2"),
        Bundled(id: "lerer_nigunim_for_babies_4_3", rawRes: "lerer_nigunim_for_babies_4_3", titleRes: "track_lerer_nigunim_for_babies_4_3"),
        Bundled(id: "lerer_nigunim_for_babies_4_4", rawRes: "lerer_nigunim_for_babies_4_4", titleRes: "track_lerer_nigunim_for_babies_4_4"),
        Bundled(id: "lerer_nigunim_for_babies_4_5", rawRes: "lerer_nigunim_for_babies_4_5", titleRes: "track_lerer_nigunim_for_babies_4_5"),
    ]
}
