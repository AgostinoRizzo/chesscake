%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%      STRATEGY - ASP MODULE        %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

#maxint = 1000.

% input facts:
% 	- move(R_from, C_from, R_to, C_to, Board_id)
% 	- piece(Row, Col, Type, Color, Board_id)
% 	- agentColor(C)
%       - attackPriority(L).
%       - tacticPriority(L).
%       - strategyPriority(L).

% guess best moves
choose(R_from, C_from, R_to, C_to) | noChoose(R_from, C_from, R_to, C_to) :- move(R_from, C_from, R_to, C_to, _).

:- choose(R_from1, C_from1, R_to1, C_to1), choose(R_from2, C_from2, R_to2, C_to2), R_from1!=R_from2.
:- choose(R_from1, C_from1, R_to1, C_to1), choose(R_from2, C_from2, R_to2, C_to2), C_from1!=C_from2.
:- choose(R_from1, C_from1, R_to1, C_to1), choose(R_from2, C_from2, R_to2, C_to2), R_to1!=R_to2.
:- choose(R_from1, C_from1, R_to1, C_to1), choose(R_from2, C_from2, R_to2, C_to2), C_to1!=C_to2.
atLeastOnChoice :- choose(_, _, _, _).
:- not atLeastOnChoice.

color(white).
color(black).

materialScore( pawn,    1 ).
materialScore( knight,  3 ).
materialScore( bishop,  3 ).
materialScore( rook,    5 ).
materialScore( queen,  10 ).
materialScore( king,  100 ).

maxMaterialScore( 300 ).

chosenBoard(Board_id) :- choose(R_from, C_from, R_to, C_to), move(R_from, C_from, R_to, C_to, Board_id).

myBoardPiece( Row, Col, Type, Color ) :- piece( Row, Col, Type, Color, Board_id ), chosenBoard( Board_id ).
myPiece(Row, Col, Type)               :- myBoardPiece( Row, Col, Type, My_color ), agentColor(My_color).
enemyPiece(Row, Col, Type)            :- myBoardPiece( Row, Col, Type, Enemy_color ), agentColor(My_color), Enemy_color!=My_color.

attack( R_from, C_from, R_to, C_to ) :- legalMove( R_from, C_from, R_to, C_to ), myBoardPiece( R_to, C_to, _, _ ).
isUnderAttack( R_to, C_to )          :- attack( _, _, R_to, C_to ).


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   king safety                                                 %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%:~ myPiece(R, C, king), isUnderAttack(R, C). [1:12]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   material score negative gap                                 %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
myMaterialScore(S)    :- S=#sum{ V, R, C : myPiece( R, C, T ), T!=king, materialScore(T,V) }, #int(S).
enemyMaterialScore(S) :- S=#sum{ V, R, C : enemyPiece( R, C, T ), T!=king, materialScore(T,V) }, #int(S).
:~ myMaterialScore(MY_S), enemyMaterialScore(EN_S), MY_S<EN_S, D=EN_S-MY_S, materialScore(knight, KN_S), D>KN_S. [D:11]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   heavy pieces safety (rooks and queens)                      %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
heavyPiece(rook).
heavyPiece(queen).
:~ myPiece(R, C, T), heavyPiece(T), isUnderAttack( R, C ), materialScore(T, MY_S),
   MIN_EN_T=#min{ EN_S : attack(R_from, C_from, R, C), enemyPiece(R_from, C_from, EN_T), materialScore(EN_T, EN_S) }, #int(MIN_EN_T),
   MY_S>MIN_EN_T, D=MY_S-MIN_EN_T. [D:10]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   light pieces safety (pawns, knights and bishops)            %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% minimize the value of my pieces not safely under attack. TODO: same for enemy!?
isSafelyUnderAttack(R, C) :- myBoardPiece(R, C, T, _), attack(R_en, C_en, R, C), myBoardPiece(R_en, C_en, T_en, _), protect(_, _, R, C),
			     materialScore(T, S), materialScore(T_en, S_en), S_en>S.
:~ myPiece(R, C, T), isUnderAttack(R, C), not isSafelyUnderAttack(R, C), materialScore(T, W). [W:9]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   tactic possibilities                                        %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% maximize the number of my forks
% minimize the number of enemy's forks
myForks(N)    :- myPiece(R, C, _), fork(R, C, N).
enemyForks(N) :- enemyPiece(R, C, _), fork(R, C, N).
:~ myForks(N), W=16-N, tacticPriority(L). [W:L]
:~ enemyForks(N), tacticPriority(L). [N:L]

% minimize the number of my pinned pieces
% maximize the number of enemy's pinned pieces
:~ myPiece(R, C, _), pinned(R, C), tacticPriority(L). [1:L]
:~ enemyPiece(R, C, _), not pinned(R, C), tacticPriority(L). [1:L]

% minimize the number of my overloaded pieces
% maximize the number of enemy's overloades pieces
:~ myPiece(R, C, _), overload(R, C), tacticPriority(L). [1:L]
:~ enemyPiece(R, C, _), not overload(R, C), tacticPriority(L). [1:L]

% minimize the number of my threaded pieces
% maximize the number of enemy's threaded pieces
:~ myPiece(R, C, _), threaded(R, C), tacticPriority(L). [1:L]
:~ enemyPiece(R, C, _), not threaded(R, C), tacticPriority(L). [1:L]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% OK!
%   isolated pawns score.                      %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

indicesDistance( I, I1, D ) :- index( I ), index( I1 ), I>=I1, D=I-I1.
indicesDistance( I, I1, D ) :- indicesDistance( I1, I, D ).

pawn( R, C, COL ) :- myBoardPiece( R, C, pawn, COL ).
myPawn( R, C )    :- myPiece( R, C, pawn ).
enemyPawn( R, C ) :- enemyPiece( R, C, pawn ).
myPawns(N)        :- N=#count{ R, C : myPawn(R, C) }, #int(N).
enemyPawns(N)     :- N=#count{ R, C : enemyPawn(R, C) }, #int(N).

% minimize the number of my isolated pawns.
% maximize the number of enemy's isolated pawns.
% isolated pawns : no friendly pawn on an adjacent file.
hasFriendlyPawnOnAdjFile(R, C) :- pawn(R, C, COL), pawn(R1, C1, COL), indicesDistance(C,C1,1). 
isolatedPawn(R, C)             :- pawn(R, C, _), not hasFriendlyPawnOnAdjFile(R,C).
myIsolatedPawns(N)             :- N=#count{ R, C : myPawn( R, C ), isolatedPawn(R, C) }, #int(N).
enemyIsolatedPawns(N)          :- N=#count{ R, C : enemyPawn( R, C ), isolatedPawn(R, C) }, #int(N).
:~ myIsolatedPawns(N), strategyPriority(L). [N:L]
:~ enemyIsolatedPawns(N), W=8-N, strategyPriority(L). [W:L]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% OK!
%   doubled pawns.                             %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

forwardRow( R_subject, R_forward, white ) :- index( R_subject ), index( R_forward ), R_subject>R_forward.
forwardRow( R_subject, R_forward, black ) :- index( R_subject ), index( R_forward ), R_subject<R_forward.

% minimize the number of my doubled pawns.
% maximize the number of enemy's doubled pawns.
% doubled pawns: pawns that have another friendly pawn on same file.
doubledPawn(R, C)    :- pawn(R, C, COL), pawn(R1, C, COL), R!=R1. 
myDoubledPawns(N)    :- N=#count{ R, C : myPawn( R, C ), doubledPawn(R, C) }, #int(N).
enemyDoubledPawns(N) :- N=#count{ R, C : enemyPawn( R, C ), doubledPawn(R, C) }, #int(N).
:~ myDoubledPawns(N), strategyPriority(L). [N:L]
:~ enemyDoubledPawns(N), W=8-N, strategyPriority(L). [W:L]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% OK!
%   connected pawns ( supported or phalanx ).  %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% supported: counts number of pawns supporting this pawn.
supportedPawn( R, C ) :- pawn( R, C, COL ), pawn( R1, C1, COL ), R1=R+1, indicesDistance(C,C1,1).
supportedPawn( R, C ) :- pawn( R, C, COL ), pawn( R1, C1, COL ), R1=R-1, indicesDistance(C,C1,1).

% phalanx: if there is friendly pawn on adjacent file and same rank.
phalanxPawn( R, C )   :- pawn( R, C, COL ), pawn( R, C1, COL ), indicesDistance(C,C1,1).

connectedPawn( R, C ) :- supportedPawn(R, C).
connectedPawn( R, C ) :- phalanxPawn(R, C).

% maximize the number of my connected pawns.
% minimize the number of enemy's connected pawns.
myConnectedPawns(N)    :- N=#count{ R, C : myPawn(R, C), connectedPawn(R, C) }, #int(N).
enemyConnectedPawns(N) :- N=#count{ R, C : enemyPawn(R, C), connectedPawn(R, C) }, #int(N).
:~ myConnectedPawns(N), W=8-N, strategyPriority(L). [W:L]
:~ enemyDoubledPawns(N), strategyPriority(L). [N:L] 

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% OK!
%   BISHOP PAIR.                               %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% try to keep my bishop pair.
% try to break enemy's boshop pair.
myBishopPair    :- NB=#count{ R, C : myPiece( R, C, bishop ) }, NB>=2, #int(NB).
enemyBishopPair :- NB=#count{ R, C : enemyPiece( R, C, bishop ) }, NB>=2, #int(NB).
:~ not myBishopPair, strategyPriority(L). [1:L]
:~ enemyBishopPair, strategyPriority(L).  [1:L]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   pieces placement bonuses.                  %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% minimize my negative placement bonuses.
% minimize enemy's positive placement bonuses.
myTotalPiecePlacementBonus(B, Pos_neg)    :- totalPiecePlacementBonus(B, Pos_neg, My_color, Board_id), chosenBoard(Board_id), agentColor(My_color).
enemyTotalPiecePlacementBonus(B, Pos_neg) :- totalPiecePlacementBonus(B, Pos_neg, En_color, Board_id), chosenBoard(Board_id), agentColor(My_color), En_color!=My_color.
:~ myTotalPiecePlacementBonus(B, n), strategyPriority(P), L=P-1. [B:L]
:~ enemyTotalPiecePlacementBonus(B, p), strategyPriority(P), L=P-1. [B:L]

% maximize my positive placement bonuses.
% maximize enemy's negative placement bonuses.
:~ myTotalPiecePlacementBonus(B, p), W=160-B, strategyPriority(P), L=P-2. [W:L]
:~ enemyTotalPiecePlacementBonus(B, n), W=160-B, strategyPriority(P), L=P-2. [W:L]

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% OK!
%   mobility score.                            %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% maximize the number of my legal moves.
% minimize the number of enemy's legal moves.
myMobility(N)    :- N=#count{ R_from, C_from, R_to, C_to : legalMove(R_from, C_from, R_to, C_to), myPiece(R_from, C_from, _) }, #int(N).
enemyMobility(N) :- N=#count{ R_from, C_from, R_to, C_to : legalMove(R_from, C_from, R_to, C_to), enemyPiece(R_from, C_from, _) }, #int(N).
:~ myMobility(N), W=400-N, strategyPriority(P), L=P-3. [W:L]
:~ enemyMobility(N), strategyPriority(P), L=P-3. [N:L]


%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   material score positive gap                                 %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%:~ myMaterialScore(V), maxMaterialScore(M), W=M+V. [W:8]
%:~ enemyMaterialScore(V), maxMaterialScore(M), W=M-V. [W:8]

% minimize the value of my pieces under attack.
% maximize the value of enemy's pieces under attack.
myValueUnderAttack(V)    :- V=#sum{ S, R, C : myPiece(R, C, T), isUnderAttack(R, C), materialScore(T, S) }, #int(V).
enemyValueUnderAttack(V) :- V=#sum{ S, R, C : enemyPiece(R, C, T), isUnderAttack(R, C), materialScore(T, S) }, #int(V).
:~ myValueUnderAttack(V), attackPriority(L). [V:L]
:~ enemyValueUnderAttack(V), maxMaterialScore(M), W=M-V, attackPriority(L). [W:L]

