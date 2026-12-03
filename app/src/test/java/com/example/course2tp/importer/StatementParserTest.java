package com.example.course2tp.importer;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class StatementParserTest {
    @Test public void splitsTaskBulletsAlsoAndNote() {
        StatementParser.Parts p = StatementParser.parse(
                "Write a Circle class that includes:\n\u2022 as private data\n"
                        + "\u2022 a public constructor,\nWrite a main function.\nNB. PI must be a constant.");
        assertEquals(1, p.task.size());
        assertEquals(2, p.requirements.size());
        assertEquals(1, p.alsoDo.size());
        assertEquals(1, p.notes.size());
    }

    @Test public void proseBecomesTaskPlusRequirements() {
        StatementParser.Parts p = StatementParser.parse(
                "Create an int_tab class that generates an array. "
                        + "The class must also have a destructor. Finally, only ami_tab may create objects.");
        assertEquals("Create an int_tab class that generates an array.", p.task.get(0));
        assertEquals(2, p.requirements.size());
    }
}