ALTER TABLE public.favorite_places
ADD CONSTRAINT favorite_note_length
CHECK (char_length(note) <= 500);