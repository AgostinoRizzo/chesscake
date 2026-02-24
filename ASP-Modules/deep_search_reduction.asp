%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   deep serch reduction - asp module         %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% input facts:
%    - move(R_from, C_from, R_to, C_to, Board_id).
%    - nextPiece(Row, Col, Type, Color, Board_id).
%    - nextLegalMoveOfBoard(R_from, C_from, R_to, C_to, Board_id).
%    - nextAgentColor(C).
%    - [capturedPiece(Type)].
%    - [inCheck].

index( 1..8 ).
square( R, C ) :- index( R ), index( C ).

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   guess the moves to reduce (deep search reduction)   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

reduce(R_from, C_from, R_to, C_to) | noReduce(R_from, C_from, R_to, C_to) :- move(R_from, C_from, R_to, C_to, _).
:- reduce(R_from1, C_from1, R_to1, C_to1), reduce(R_from2, C_from2, R_to2, C_to2), R_from1!=R_from2.
:- reduce(R_from1, C_from1, R_to1, C_to1), reduce(R_from2, C_from2, R_to2, C_to2), C_from1!=C_from2.
:- reduce(R_from1, C_from1, R_to1, C_to1), reduce(R_from2, C_from2, R_to2, C_to2), R_to1!=R_to2.
:- reduce(R_from1, C_from1, R_to1, C_to1), reduce(R_from2, C_from2, R_to2, C_to2), C_to1!=C_to2.
atLeastOnChoice :- reduce(_, _, _, _).
:- not atLeastOnChoice.

chosenBoard(Board_id)                      :- reduce(R_from, C_from, R_to, C_to), move(R_from, C_from, R_to, C_to, Board_id).
choosenBoardPiece( Row, Col, Type, Color ) :- nextPiece( Row, Col, Type, Color, Board_id ), chosenBoard( Board_id ).
myNextPiece(Row, Col, Type)                :- choosenBoardPiece( Row, Col, Type, My_color ), nextAgentColor(My_color).
enemyNextPiece(Row, Col, Type)             :- choosenBoardPiece( Row, Col, Type, Enemy_color ), nextAgentColor(My_color), Enemy_color!=My_color.
nextLegalMove(R_from, C_from, R_to, C_to)  :- nextLegalMoveOfBoard(R_from, C_from, R_to, C_to, Board_id), chosenBoard(Board_id).
nextAttack( R_from, C_from, R_to, C_to )   :- nextLegalMove( R_from, C_from, R_to, C_to ), choosenBoardPiece( R_to, C_to, _, _ ).
isNextUnderAttack( R_to, C_to )            :- nextAttack( _, _, R_to, C_to ).

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   common deep reduction conditions   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% 

% do not reduce these types of moves:
%    - tactical moves ( captures and promotions ).
%    - moves while in check.
%    - move which give check
:- capturedPiece(_). 
:- inCheck.
:- enemyNextPiece(Row, Col, king), isNextUnderAttack( R_to, C_to ).

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   less common deep reduction conditions   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% 

% do not reduce these types of moves:
%    - any pawn moves.
%    - moves threatening the king area.
%    - tactically threatening moves.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R, C1=C+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), C1=C, R1=R+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R+1, C1=C+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R-1, C1=C+1.
adjSquares( R, C, R1, C1 ) :- adjSquares( R1, C1, R, C ).

movedPiece(R_to, C_to, Type) :- reduce(_, _, R_to, C_to), enemyNextPiece(R_to, C_to, Type).

:- reduce(_, _, R_to, C_to), enemyNextPiece(R_to, C_to, pawn).
:- movedPiece(R_from, C_from, _), nextAttack( R_from, C_from, R_to, C_to ), myNextPiece(R_king, C_king, king), adjSquares(R_to, C_to, R_king, C_king).

:- fork(_, _, _).
:- pinned(_, _).
:- overload(_, _).
:- threaded(_, _).

