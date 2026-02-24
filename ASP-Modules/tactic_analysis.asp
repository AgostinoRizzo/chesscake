%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   tactic threatening analysis - asp module   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

% input facts:
%    - piece(Row, Col, Type, Color).                      [from evaluation.asp]
%    - movement(R_from, C_from, R_to, C_to, Board_id).    [from movements_analysis.asp]
%    - legalMove(R_from, C_from, R_to, C_to, Board_id).   [from movements_analysis.asp]

#maxint = 300.

%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
% material score:                       %
%    - pawn     = 1                     %
%    - knight   = 3                     %
%    - bishop   = 3                     %
%    - rook     = 5                     %
%    - queen    = 10                    %
%    - king     = infinity              %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

materialScore( pawn,    1 ).
materialScore( knight,  3 ).
materialScore( bishop,  3 ).
materialScore( rook,    5 ).
materialScore( queen,  10 ).
materialScore( king,  100 ).

maxMaterialScore( 40 ).

%attack( R_from, C_from, R_to, C_to )   :- legalMove( R_from, C_from, R_to, C_to ), piece( R_to, C_to, _, _ ).
%isUnderAttack( R_to, C_to )            :- attack( _, _, R_to, C_to ).

%%%%%%%%%%%%%%%%%%%
%   fork tactic   %
%%%%%%%%%%%%%%%%%%%

% use one piece to attack two or more of the opponent's pieces simultaneously, 
% with the aim to achieve material advantage.
fork( R_from, C_from, N ) :- myBoardPiece( R_from, C_from, TYPE_from,_ ), N=#count{ R_to, C_to : attack( R_from, C_from, R_to, C_to ) }, N>=2, #int(N).

forkDescription( R_from, C_from, R_to1, C_to1, R_to2, C_to2 ) :- attack( R_from, C_from, R_to1, C_to1 ), 
								 attack( R_from, C_from, R_to2, C_to2 ), 
								 R_to1<R_to2.
forkDescription( R_from, C_from, R_to1, C_to1, R_to2, C_to2 ) :- attack( R_from, C_from, R_to1, C_to1 ), 
								 attack( R_from, C_from, R_to2, C_to2 ), 
								 C_to1<C_to2.

%%%%%%%%%%%%%%%%%%
%   pin tactic   %
%%%%%%%%%%%%%%%%%%

% inhibits an opponent piece from moving, because doing so would expose a more valuable ( or vulnerable ) piece behind it. 
% if the pinned piece cannot move because doing so would produce a check, the pin is called absolute.
pinned( R_to1, C_to1 ) :- attack( R_from, C_from, R_to1, C_to1 ), myBoardPiece( R_to1, R_to1, Type1, Col ), 
			  movement( R_from, C_from, R_to2, C_to2 ), myBoardPiece( R_to2, C_to2, Type2, Col ), 
			  not pieceInTheMiddle( R_to1, C_to1, R_to2, C_to2 ),
			  materialScore(Type1, V1), materialScore(Type2, V2), V1<V2.

pinDescription(R,C) :- pinned( R, C ).

%%%%%%%%%%%%%%%%%%%%%%%
%   overload tactic   %
%%%%%%%%%%%%%%%%%%%%%%%
protect( R_from, C_from, R_to, C_to )   :- movement( R_from, C_from, R_to, C_to ), myBoardPiece( R_from, C_from, Type, Col ),
					   myBoardPiece( R_to, C_to, _, Col ),
					   Type!=knight, not pieceInTheMiddle( R_from, C_from, R_to, C_to ).
protect( R_from, C_from, R_to, C_to )   :- movement( R_from, C_from, R_to, C_to ), myBoardPiece( R_from, C_from, knight, Col ),
					   myBoardPiece( R_to, C_to, _, Col ).

overloadDescription( R_from, C_from, R_to1, C_to1, R_to2, C_to2 ) :- protect( R_from, C_from, R_to1, C_to1 ), protect( R_from, C_from, R_to2, C_to2 ), R_to1<R_to2,
			      		 			     isUnderAttack( R_to1, C_to1 ), isUnderAttack( R_to2, C_to2 ).
overloadDescription( R_from, C_from, R_to1, C_to1, R_to2, C_to2 ) :- protect( R_from, C_from, R_to1, C_to1 ), protect( R_from, C_from, R_to2, C_to2 ), C_to1<C_to2,
			      		 			     isUnderAttack( R_to1, C_to1 ), isUnderAttack( R_to2, C_to2 ).
overload( R_from, C_from ) :- overloadDescription( R_from, C_from, R_to1, C_to1, R_to2, C_to2 ).


%%%%%%%%%%%%%%%%%%%%%%%
%   threaded tactic   %
%%%%%%%%%%%%%%%%%%%%%%%
threaded( R_to1, C_to1 ) :- attack( R_from, C_from, R_to1, C_to1 ), myBoardPiece( R_to1, R_to1, Type1, Col ), 
			    movement( R_from, C_from, R_to2, C_to2 ), myBoardPiece( R_to2, C_to2, Type2, Col ), 
			    not pieceInTheMiddle( R_to1, C_to1, R_to2, C_to2 ),
			    materialScore(Type1, V1), materialScore(Type2, V2), V1>V2.	

threadedDescription(R,C) :- threaded( R, C ).			       
