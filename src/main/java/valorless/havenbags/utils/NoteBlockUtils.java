package valorless.havenbags.utils;

import java.util.*;
import org.bukkit.event.Listener;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.Note;
import org.bukkit.Note.Tone;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

/**
 * Utility helpers for comparing and resolving note block note values.
 */
public class NoteBlockUtils implements Listener {

	// Note IDs are 0–11 for F# to E (12 notes in an octave)
	// NoteBlock.getNote().getId() returns 0–24 (across octaves)

	/**
	 * Compares a note block's instrument and note id against expected values.
	 *
	 * @param noteBlock note block data to compare
	 * @param instrument expected instrument name
	 * @param note expected note id (0-24)
	 * @return {@code true} when instrument and note both match
	 */
	@SuppressWarnings("deprecation")
	public static Boolean compareNoteBlock(NoteBlock noteBlock, String instrument, int note) {
		if (noteBlock == null || instrument == null) {
			Log.debug("[NoteBlockUtils] NoteBlock or instrument is null.");
			return false;
		}

		// Check if the NoteBlock's instrument matches
		Log.debug("[NoteBlockUtils] Comparing NoteBlock instrument: " + noteBlock.getInstrument() + " with instrument: " + instrument);
		if (!noteBlock.getInstrument().toString().equalsIgnoreCase(instrument)) return false;

		// Check if the NoteBlock's note matches
		try {
			Log.debug("[NoteBlockUtils] Comparing NoteBlock note: " + noteBlock.getNote().getId() + " with note: " + note);
			return noteBlock.getNote().getId() == note;
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
			return false; // Invalid note name
		}
	}

	/**
	 * Returns a string representation of the note block's instrument and note.
	 *
	 * @param noteBlock note block data to describe
	 * @return formatted string with instrument and note id
	 */
	public static String getNoteBlockInfo(NoteBlock noteBlock) {
		if (noteBlock == null) return null;
		return String.format("Instrument: %s, Note: %d", noteBlock.getInstrument(), noteBlock.getNote().getId());
	}
	
	// Defines the 12 semitones in one octave (F#0=0)
    private static final Tone[] TONES = {
        Tone.F, Tone.F, Tone.G, Tone.G, Tone.A, Tone.A, Tone.B, Tone.C, Tone.C, Tone.D, Tone.D, Tone.E
    };
    private static final boolean[] SHARPS = {
        true, false, true, false, true, false, false, true, false, true, false, false
    };

	/** Cached mapping from legacy note id (0-24) to Bukkit {@link Note}. */
    public static final HashMap<Integer, Note> noteIndexMap = new HashMap<>();

    static {
        for (int i = 0; i <= 24; i++) {
            int octave = i / 12;          // 0, 1, or 2
            int noteIndex = i % 12;       // 0 - 11
            Tone tone = TONES[noteIndex];
            boolean sharp = SHARPS[noteIndex];
            noteIndexMap.put(i, new Note(octave, tone, sharp));
        }
    }
    
	/**
	 * Gets a Bukkit note from its legacy note-block index.
	 *
	 * @param index note index from 0 to 24
	 * @return resolved {@link Note} instance
	 * @throws IllegalArgumentException when index is outside 0-24
	 */
    public static Note getNote(int index) {
    	if (index < 0 || index > 24) {
			throw new IllegalArgumentException("Note index must be between 0 and 24.");
		}
		return noteIndexMap.get(index);
    }
    
}
