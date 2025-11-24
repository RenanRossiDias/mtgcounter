import Dexie from 'dexie';

export const db = new Dexie('mtg-counter');

db.version(1).stores({
  decks: '++id, name',
  matches: '++id, date',
});
