# Debug commands

These require operator permissions (level 2):

- `/domain list | add | remove | reset`: view and change a player's unlocked domains
- `/spirit …`: view and change Enlightenment and Corruption (see [Spirituality commands](#spirituality-commands) below)
- `/encase`: encase yourself in Spell Ice (for testing Frozen)

## Spirituality Commands

These commands are intended primarily for testing and debugging the Spirituality system.

All commands require permission level 2 (operator).


### `/spirit`


Displays the player's current spiritual state.

`/spirit`

Shows:

- Current Enlightenment
- Maximum Enlightenment
- Current Corruption
- Maximum Corruption
- Current Expyr stage 

--- 
### Corruption

#### Check Corruption
```
/spirit corruption
```

Displays the player's current corruption and Expyr stage.

#### Set Corruption

```
/spirit corruption set <amount>
```

Sets corruption to the specified value. Example:

```
/spirit corruption set 60
```

Corruption can range from 0 to 100. Increasing corruption may reduce the player's current Enlightenment if it exceeds the new Enlightenment maximum.

#### Add Corruption

`/spirit corruption add <amount>`

Adds the specified amount of corruption. Example:
```
/spirit corruption add 10
```

#### Reset Corruption
```
/spirit corruption reset
```
Sets corruption to 0.

---
### Enlightenment
#### Check Enlightenment

```
/spirit enlightenment
```
Displays the player's current Enlightenment and its current maximum.

#### Set Enlightenment
```
/spirit enlightenment set <amount>
```
Sets Enlightenment to the specified value, subject to its current maximum.
Example:

```
/spirit enlightenment set 50
```
Enlightenment cannot exceed its current maximum, which is determined by corruption.

#### Add Enlightenment
```
/spirit enlightenment add <amount>
```
Adds the specified amount of Enlightenment, up to the current maximum. Example:
```
/spirit enlightenment add 10
```

#### Reset Enlightenment
```
/spirit enlightenment reset
```
Sets Enlightenment to 0.

---
### Reset Everything

```
/spirit reset
```

Resets both:
```
Enlightenment: 0
Corruption: 0
```


Useful for quickly resetting a player's state during testing.