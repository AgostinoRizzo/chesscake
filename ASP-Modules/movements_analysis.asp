%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   pieces movements - asp module                        % 
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

index( 1..8 ).
color( white ).
color( black ).


square( R, C )               :- index( R ), index( C ).
busySquare( R, C )           :- square( R, C ), choosenBoardPiece( R, C, _, _ ).
enemyBusySquare( R, C, Col ) :- busySquare( R, C ), choosenBoardPiece( R, C, _, Col_piece ), color( Col ), Col_piece!=Col.
emptySquare( R, C )          :- square( R, C ), not busySquare( R, C ).
targetSquare( R, C, Col )    :- emptySquare( R, C ), color( Col ).
targetSquare( R, C, Col )    :- enemyBusySquare( R, C, Col ).



%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   King movement:                                           %
%       - The king moves one square in any direction.        %
%         The king also has a special move called castling   % 
%         that involves also moving a rook.                  %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R, C1=C+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), C1=C, R1=R+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R+1, C1=C+1.
adjSquares( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R1=R-1, C1=C+1.
adjSquares( R, C, R1, C1 ) :- adjSquares( R1, C1, R, C ).

kingMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, king, C ),
                                              adjSquares( R_from, C_from, R_to, C_to ).





%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   Rook movement:                                               %
%       - The rook can move any number of squares along a rank   % 
%         or file, but cannot leap over other pieces.            %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

squaresOnAxes( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), R=R1.
squaresOnAxes( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), C=C1.

pieceInTheMiddle( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), choosenBoardPiece( R2, C2, _, _ ), R=R1, R=R2, C2>C, C2<C1.
pieceInTheMiddle( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), choosenBoardPiece( R2, C2, _, _ ), C=C1, C=C2, R2>R, R2<R1.
pieceInTheMiddle( R, C, R1, C1 ) :- squaresOnDiagonals( R, C, R1, C1 ), choosenBoardPiece( R2, C2, _, _ ),
                                    squaresOnDiagonals( R2, C2, R, C ), squaresOnDiagonals( R2, C2, R1, C1 ),
                                    R2>R, C2>C, R2<R1, C2<C1.
pieceInTheMiddle( R, C, R1, C1 ) :- squaresOnDiagonals( R, C, R1, C1 ), choosenBoardPiece( R2, C2, _, _ ),
                                    squaresOnDiagonals( R2, C2, R, C ), squaresOnDiagonals( R2, C2, R1, C1 ),
                                    R2>R, C2<C, R2<R1, C2>C1.
pieceInTheMiddle( R, C, R1, C1 ) :- pieceInTheMiddle( R1, C1, R, C ).                                                         

rookMovement( R_from, C_from, R_to, C_to )  :- choosenBoardPiece( R_from, C_from, rook, C ),
                                               squaresOnAxes( R_from, C_from, R_to, C_to ), R_from!=R_to.
rookMovement( R_from, C_from, R_to, C_to )  :- choosenBoardPiece( R_from, C_from, rook, C ),
                                               squaresOnAxes( R_from, C_from, R_to, C_to ), C_from!=C_to.



%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   Bishop movement:                                             %
%       - The bishop can move any number of squares diagonally   % 
%         but cannot leap over other pieces.                     %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

indicesDistance( I, I1, D ) :- index( I ), index( I1 ), I>=I1, D=I-I1.
indicesDistance( I, I1, D ) :- indicesDistance( I1, I, D ).

squaresOnDiagonals( R, C, R1, C1 ) :- square( R, C ), square( R1, C1 ), indicesDistance( R, R1, D ), indicesDistance( C, C1, D ).


bishopMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, bishop, C ),
                                                squaresOnDiagonals( R_from, C_from, R_to, C_to ), R_from!=R_to, C_from!=C_to.




%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   Queen movement:                                              %
%       - The queen combines the power of a rook and bishop      %
%         and can move any number of squares along a rank,       %
%         file, or diagonal, but cannot leap over other pieces.  %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

queenMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, queen, C ), 
                                               squaresOnAxes( R_from, C_from, R_to, C_to ), R_from!=R_to.
queenMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, queen, C ), 
                                               squaresOnAxes( R_from, C_from, R_to, C_to ), C_from!=C_to.
queenMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, queen, C ), 
                                               squaresOnDiagonals( R_from, C_from, R_to, C_to ), R_from!=R_to, C_from!=C_to.





%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   Knight movement:                                                 %
%       - The knight moves to any of the closest squares             %
%         that are not on the same rank, file, or diagonal,          %
%         thus the move forms an "L"-shape: two squares vertically   %
%         and one square horizontally, or two squares horizontally   % 
%         and one square vertically. The knight is the only piece    %
%         that can leap over other pieces.                           %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

knightMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, knight, C ),
                                                indicesDistance( R_from, R_to, 2 ), indicesDistance( C_from, C_to, 1 ).
knightMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, knight, C ),
                                                indicesDistance( R_from, R_to, 1 ), indicesDistance( C_from, C_to, 2 ).




%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
%   Pawn movement:                                                         %
%       - The pawn can move forward to the unoccupied square immediately   % 
%         in front of it on the same file, or on its first move it can     % 
%         advance two squares along the same file, provided both           %
%         squares are unoccupied; or the pawn can capture an opponent's    %
%         piece on a square diagonally in front of it on an adjacent       %
%         file, by moving to that square                                   %
%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%

forwardRow( R_subject, R_forward, white ) :- index( R_subject ), index( R_forward ), R_subject>R_forward.
forwardRow( R_subject, R_forward, black ) :- index( R_subject ), index( R_forward ), R_subject<R_forward.

startingPawnRow( white, 7 ).
startingPawnRow( black, 2 ).

pawnMovement( R_from, C_from, R_to, C_from ) :- choosenBoardPiece( R_from, C_from, pawn, Col ),
                                                indicesDistance( R_from, R_to, 1 ), forwardRow( R_from, R_to, Col ).
pawnMovement( R_from, C_from, R_to, C_from ) :- choosenBoardPiece( R_from, C_from, pawn, Col ), startingPawnRow( Col, R_from ),
                                                indicesDistance( R_from, R_to, 2 ), forwardRow( R_from, R_to, Col ).
pawnMovement( R_from, C_from, R_to, C_to ) :- choosenBoardPiece( R_from, C_from, pawn, Col ), enemyBusySquare( R_to, C_to, Col ), 
                                              indicesDistance( R_from, R_to, 1 ), indicesDistance( C_from, C_to, 1 ), forwardRow( R_from, R_to, Col ).


movement( R_from, C_from, R_to, C_to ) :- pawnMovement  ( R_from, C_from, R_to, C_to ).
movement( R_from, C_from, R_to, C_to ) :- knightMovement( R_from, C_from, R_to, C_to ).
movement( R_from, C_from, R_to, C_to ) :- bishopMovement( R_from, C_from, R_to, C_to ).
movement( R_from, C_from, R_to, C_to ) :- rookMovement  ( R_from, C_from, R_to, C_to ).
movement( R_from, C_from, R_to, C_to ) :- queenMovement ( R_from, C_from, R_to, C_to ).
movement( R_from, C_from, R_to, C_to ) :- kingMovement  ( R_from, C_from, R_to, C_to ).


nextLegalMove( R_from, C_from, R_to, C_to ) :- movement( R_from, C_from, R_to, C_to ), choosenBoardPiece( R_from, C_from, Type, Col ), 
					   Type!=knight, Type!=pawn, targetSquare( R_to, C_to, Col ),
                                           not pieceInTheMiddle( R_from, C_from, R_to, C_to ).
nextLegalMove( R_from, C_from, R_to, C_to ) :- movement( R_from, C_from, R_to, C_to ), choosenBoardPiece( R_from, C_from, knight, Col ), 
					   targetSquare( R_to, C_to, Col ).
nextLegalMove( R_from, C_from, R_to, C_to ) :- movement( R_from, C_from, R_to, C_to ), choosenBoardPiece( R_from, C_from, pawn, Col ), 
					   indicesDistance( C_from, C_to, 0 ), emptySquare( R_to, C_to ).
nextLegalMove( R_from, C_from, R_to, C_to ) :- movement( R_from, C_from, R_to, C_to ), choosenBoardPiece( R_from, C_from, pawn, Col ), 
					   indicesDistance( C_from, C_to, 1 ), targetSquare( R_to, C_to, Col ).
