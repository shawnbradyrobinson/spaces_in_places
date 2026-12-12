# COMS 3090: SpacesInPlaces (1_SD_2)

## Frontend: Shawn Robinson & Andrew Luebbers
## Backend: Isaiah Pridie & Marian Eluszkiewicz


## Description
SpacesInPlaces is a location-based interactive community app that provides users with various pin types that they can place wherever they walk. 

[Here is a video breakdown of the app's features](https://www.youtube.com/watch?v=x02Bm5fDu9I&list=PLTRxabKDXH4c&index=35)

Your pin choices are:

### STATIC PINS
Static Pins represent static text updates placed on the map for others to read. Maybe it's a warning about a sidewalk closed for construction. Maybe it's an announcement that there are free pancakes in the library until 11AM. It could also just be a quick quip or joke. You can think of Static Pins as SpacesInPlaces' version of a "Facebook Status" 

### DYNAMIC PINS 
Dynamic Pins give users a way to chat in real time with others via websockets. When creating a Dynamic Pin, users can set a topic, an "invite only" flag on or off, and a lobby capacity, meaning you can completely determine what sort of live social interaction you're interested in! Maybe you want to have a personal study chat with just two close friends who are nearby but not right with you. Maybe you want to goof off with anybody and everybody that's currently in Parks Library. The choice is yours! 

### GAME PINS
Game Pins allow users to both produce, and particpate in, asymmetric game experiences within the places they travel. Currently, SpacesInPlaces supports one game type: Hangman! Users are able to set a secret work as they create their Game Pin, and then check back in throughout their day to see the wins, losses, and rage quits (abrupt exits without completion) that their game has generated. Other users can see this pin on the app, and PLAY the game themselves! User results are sent to our backend, where they update the game's stats for both parties. 

Game Pin is intended to be a versatile pin type that supports other GameTypes in the future -- Technology on the backend and frontend is built out in such a way that all it takes is for the Game Activities themselves to be created, and to call our systems correctly! 

### POLL PINS
Poll Pins allow the user that creates them to set a poll question and options. Other users of the app are then able to vote on the poll and see the current results. Once again, there is an asymmetric breakdown of roles: the creator can see results and all other users can actively take the poll. If the creator of the poll wants more time to be added because they aren't seeing the participation on the poll they hoped for or expected, they can also extend the poll right from the map screen to let it stay on the map longer without expiring! 

### RSVPINS
Last but not least, there are RSVPins, which allow users to set out events and how many people they would care to have attend them. The creator of the pin can view an actively updated attenddee list, with the information of those who have RSVP'd attached. Meanwhile, all other users are able to decide whether they want to RSVP or decline this event invitation when they come across it on the map.  

## Other App Features 
The app also supports a custom photo library for each user. Currently these photos are only accessible within the user profile panel, but the technology exists on the backend to support adding photos to pins as well! 

Moderators and Admin are additional user types that provide custom options and unique modification privileges from the standard user profile panel. 

## Example GIFs 
![Map Screen 1](readme_assets/Animation.gif)
## --
![Game Pin Screen](readme_assets/gamepin.gif)
## --
![Poll Pin Screen](readme_assets/pollpin.gif)




## Installation
Currently, the best way to install and use SpacesInPlaces is to clone this repo onto a local machine that has Android Studio also installed. The app is built on: 
- openjdk 21.0.13 
- Android 15.0+ 
- Android Studio Quail 3 

We have tested this app on both physical hardware (Samsung Galaxy Tab S10 FE) as well as a Google Pixel 8 via emulation. Using either of these targets is guaranteed to work, though many other targets also should be compatible! 

## :1st_place_medal: Accolades & Awards :1st_place_medal:
Isaiah Pridie, Shawn Robinson - "Best Coder" awards in a class section of approximately 49 students 

## Contact & Support 
If you'd like to talk more about this app, here are our academic emails:
#### FRONTEND
- Shawn Robinson: shawnr@iastate.edu
- Andrew Luebbers: andlue@iastate.edu

#### BACKEND
- Isaiah Pridie: ipridie@iastate.edu
- Marian Eluszkiewicz: marian35@iastate.edu


## Authors and acknowledgment
This project is indebted to tutorials provided by our instructors for us to get our foot in the door on many important technological milestones. These include topics such as setting up roundtrip communication with Volley, modeling and routing data with Springboot, and setting up websocket communication between users. We are all highly appreciative of this support in allowing our ideas to flourish! Here is full credit to each member of that team: 
- Simantra Mitra
- Ashwin K J
- Swarna Das
- Shrestha Banerjee
- Srijita Chandra
- Md Solaiman Hosen
- Md Muzakker Hossain
- Isaac Irving
- Md Rasel Khondokar 
- Pranava Sai Maganti
- Yididiya Nadew 
- Anwar Zahid 


