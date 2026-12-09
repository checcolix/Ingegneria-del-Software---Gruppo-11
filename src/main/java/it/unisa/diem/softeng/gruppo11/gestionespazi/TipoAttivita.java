/*
* @file TipoAttivita.java
 * @brief Definisce le tipologie di attività previste per una prenotazione.
*
 * Questo file contiene la definizione di un'enumerazione che
 * identifica le diverse tipologie di attività che possono
 * essere associate alla prenotazione di un'aula.
*
 * @author Francesco Annecchiarico
* @date 30 November 2026
 * @version 1.1
 *
*/
package it.unisa.diem.softeng.gruppo11.gestionespazi;

/**
 * @brief Rappresenta le tipologie di attività associabili a una prenotazione.
 *
 * L'enumerazione TipoAttivita definisce un insieme finito
 * di valori utilizzabili per classificare le attività
 * previste durante l'utilizzo di un'aula.
 *
 * Comprende le seguenti tipologie: lezione frontale,
 * lezione a distanza, esame, laboratorio ed esercitazione o altro.
 *
 * @see Prenotazione
 */
public enum TipoAttivita {
    LezioneFrontale, LezioneADistanza, Esame, Laboratorio, Esercitazione, Seminario,Altro;
}